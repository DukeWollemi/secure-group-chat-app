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

           promptForName();
           if (username != null) {
               chatRoom.join(this, username);
               readLoop();
           }
       } catch (IOException e) {
           e.printStackTrace();
       } finally {
           try {
               disconnect();
           } catch (IOException e) {
               throw new RuntimeException(e);
           }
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
    private void promptForName() throws IOException {
        while (true) {
            out.println("Enter your name: ");
            String input = in.readLine();

            if (input == null || input.isEmpty()) {
                continue;
            }
            username = input;
            break;
        }
    }

    // while ((line = in.readLine()) != null): handleLine(line)
    private void readLoop() throws IOException {
       String line;
       while (running && (line = in.readLine()) != null) {
           if(line.startsWith("/")) {
              String[] p = line.substring(1).trim().split("\\s+");
              String name = p.length > 0 ? p[0] : "";
              String[] args = Arrays.copyOfRange(p, 1, p.length);
              commandRegistry.executeCommand(name, this, args);
           } else {
               chatRoom.broadcast(username, line);
           }
       }
    }

    // "/quit" or other command -> handle; else room.broadcast(username, line)
    /*private void handleLine(String line) {
        if (line.equals("/quit")) {
            disconnect();
        } else {
            chatRoom.broadcast(username, line);
        }
    }*/

    public void stop() {
        running = false;
    }

    // room.leave(username), broadcast "X left", close socket (in finally)
    public void disconnect() throws IOException {
        if (username != null) {
            chatRoom.leave(this, username);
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
