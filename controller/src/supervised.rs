// The Home pipes are untrusted. A stalled writer, partial line or unread
// response must never hold the decision channel hostage.
use crate::{
    broker::{local::Planner, Broker},
    dispatch,
};
use serde_json::json;
use std::{
    fs::File,
    io::{self, Read, Write},
    os::{fd::FromRawFd, unix::net::UnixDatagram},
};

pub fn run() -> io::Result<()> {
    let mut broker = Broker::open("balance.json".into())?;
    let planner = Planner::open();
    // SAFETY: guard installs a connected Unix packet socket at 3 before exec.
    // Validate it before taking ownership. Stdin and stdout are private pipes.
    if unsafe { libc::fcntl(3, libc::F_GETFD) } < 0 {
        return Err(io::ErrorKind::NotConnected.into());
    }
    let (mut home, mut reply, control) = unsafe {
        (
            File::from_raw_fd(0),
            File::from_raw_fd(1),
            UnixDatagram::from_raw_fd(3),
        )
    };
    control.peer_addr()?;
    if unsafe { libc::fcntl(1, libc::F_SETFL, libc::O_NONBLOCK) } < 0 {
        return Err(io::Error::last_os_error());
    }
    let mut shown = None;
    let mut input = Vec::new();
    let mut buf = [0u8; 4096];
    let mut fds = [0, 3].map(|fd| libc::pollfd {
        fd,
        events: libc::POLLIN,
        revents: 0,
    });
    loop {
        // SAFETY: two initialized, writable pollfd entries.
        if unsafe { libc::poll(fds.as_mut_ptr(), 2, -1) } < 0 {
            return Err(io::Error::last_os_error());
        }
        if fds.iter().any(|f| f.revents & !libc::POLLIN != 0) {
            return Ok(());
        }
        if fds[1].revents != 0 {
            let n = control.recv(&mut buf)?;
            if n == 0 || n > 40 {
                return Err(io::ErrorKind::InvalidData.into());
            }
            let request = std::str::from_utf8(&buf[..n]).unwrap_or("");
            control.send(broker.console(request, &mut shown).as_bytes())?;
        }
        if fds[0].revents != 0 {
            let n = home.read(&mut buf)?;
            if n == 0 {
                return Ok(());
            }
            for &byte in &buf[..n] {
                input.push(byte);
                if input.len() > 16384 {
                    return Err(io::ErrorKind::InvalidData.into());
                }
                if byte == b'\n' {
                    let result = dispatch(&mut broker, |p| planner.propose(p), &input)
                        .unwrap_or_else(|msg| json!({"error":msg}));
                    writeln!(reply, "{result}")?;
                    input.clear();
                }
            }
        }
    }
}
