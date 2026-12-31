package os.intent;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONObject;
import static java.nio.charset.StandardCharsets.UTF_8;

/** A single authenticated request over ADB reverse. No HTTP listener on Android. */
final class Channel {
    private volatile Socket socket;

    void stop() {
        Socket active = socket;
        if (active != null) try { active.close(); } catch (IOException ignored) {}
    }

    JSONObject call(Context context, JSONObject request) throws Exception {
        byte[] key = Files.readAllBytes(new File(context.getFilesDir(), "key").toPath());
        SecretKeySpec secret = new SecretKeySpec(key, "AES");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        try (Socket client = new Socket()) {
            socket = client;
            client.connect(new InetSocketAddress("127.0.0.1", 38761), 3000);
            client.setSoTimeout(55000);
            DataInputStream input = new DataInputStream(client.getInputStream());
            DataOutputStream output = new DataOutputStream(client.getOutputStream());
            byte[] challenge = new byte[16], nonce = new byte[12];
            input.readFully(challenge);
            new SecureRandom().nextBytes(nonce);
            cipher.init(Cipher.ENCRYPT_MODE, secret, new GCMParameterSpec(128, nonce));
            cipher.updateAAD(challenge);
            byte[] data = cipher.doFinal(request.toString().getBytes(UTF_8));
            output.writeInt(data.length + nonce.length);
            output.write(nonce);
            output.write(data);
            int length = input.readInt();
            if (length < 28 || length > 16384) throw new IOException("Invalid frame");
            byte[] reply = new byte[12], body = new byte[length - 12];
            input.readFully(reply);
            input.readFully(body);
            cipher.init(Cipher.DECRYPT_MODE, secret, new GCMParameterSpec(128, reply));
            cipher.updateAAD(nonce);
            return new JSONObject(new String(cipher.doFinal(body), UTF_8));
        } finally {
            socket = null;
        }
    }
}
