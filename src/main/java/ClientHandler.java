package main.java;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;

public class ClientHandler implements MessageListener, Runnable {
    private final Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String username;
    private ChatRoom chatRoom;
    private CommandRegistry commandRegistry;
    private volatile boolean running = true;

    public ClientHandler(Socket socket, ChatRoom chatRoom, CommandRegistry commandRegistry) {
        this.socket = socket;
        this.chatRoom = chatRoom;
        this.commandRegistry = commandRegistry;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            if (promptForName()) {
                socket.setSoTimeout(10 * 60 * 1000);
                readLoop();
            }
        } catch (IOException e) {
            if (running) {
                e.printStackTrace();
            }
        } finally {
            disconnect();
        }
    }

    // synchronized: out.println(message)
    @Override
    public void onMessageReceived(String sender, String message) {
        synchronized (out) {
            out.println(sender + ": " + message);
        }
    }

    // sends "Enter your name:", read line, validates, retry
    private boolean promptForName() throws IOException {
        while (true) {
            out.println("Enter your name: ");
            String input = in.readLine();

            if (input == null) {
                return false; // Client disconnected
            }

            input = input.trim();
            if (input.isEmpty()) {
                continue;
            }

            if (chatRoom.join(this, input)) {
                this.username = input;
                return true;
            } else {
                out.println("Name '" + input + "' is already taken. Please choose another.");
            }
        }
    }

    // while ((line = in.readLine()) != null): handleLine(line)
    private void readLoop() throws IOException {
       String line;
       while (running && (line = in.readLine()) != null) {
           if(line.startsWith("/")) {
              String[] p = line.substring(1).trim().split("\\s+");
              String name;
               if (p.length > 0)
                   name = p[0];
               else
                   name = "";
               String[] args = Arrays.copyOfRange(p, 1, p.length);
              commandRegistry.executeCommand(name, this, args);
           } else {
               chatRoom.broadcast(username, line);
           }
       }
    }

    public void stop() throws IOException {
        running = false;
        disconnect();
    }

    // room.leave(username), broadcast "X left", close socket (in finally)
    public synchronized void disconnect() {
        if (username != null) {
            chatRoom.leave(this, username);
            username = null;
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
