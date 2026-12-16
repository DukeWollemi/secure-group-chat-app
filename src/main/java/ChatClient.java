package main.java;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatClient {
    private final String host;
    private final int port;
    private final ConnectionFactory factory;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean running;

    ChatClient(String host, int port, ConnectionFactory factory) {
        this.host = host;
        this.port = port;
        this.factory = factory;
    }

    // connect, start receiver thread, then run sendLoop() on the main thread
    void start() {
        try {
            connect();
            running = true;

            Thread receiverThread = new Thread(this::receiveLoop);
            receiverThread.start();

            sendLoop();
        } catch (Exception e) {
            System.err.println("Connection error: " + e.getMessage());
        } finally {
            close();
        }
    }

    private void connect() throws IOException {
        socket = factory.createSocket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    private void sendLoop() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        try {
            String line;
            while (running && (line = reader.readLine()) != null) {
                out.println(line);

                if (line.equalsIgnoreCase("/quit")) {
                    running = false;
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading console input: " + e.getMessage());
        }
    }

    private void receiveLoop() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                System.out.println(line);
                System.out.flush();
            }
        } catch (Exception e) {
            if (running) {
                System.err.println("Disconnected from server.");
            }
        } finally {
            if (running) {
                System.out.println("Server closed the connection.");
                running = false;
            }
        }
    }

    private void close() {
        running = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        String host = "localhost";
        int port = 8080;
        ConnectionFactory factory = new PlainConnectionFactory();
        ChatClient client = new ChatClient(host, port, factory);
        client.start();
    }
}
