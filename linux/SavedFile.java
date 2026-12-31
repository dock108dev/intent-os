package os.intent;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;

/** Publish a complete file before reporting success. */
final class SavedFile {
    static void save(Path file,String value) throws IOException {
        Path tmp=Path.of(file+".pending");
        if(Files.isDirectory(tmp,LinkOption.NOFOLLOW_LINKS)) throw new IOException();
        Files.deleteIfExists(tmp);
        Files.writeString(tmp,value,StandardOpenOption.CREATE_NEW,StandardOpenOption.SYNC);
        Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE);
        try(var dir=FileChannel.open(file.toAbsolutePath().getParent(),StandardOpenOption.READ)) {dir.force(true);}
        if(!Files.readString(file).equals(value)) throw new IOException();
    }
}
