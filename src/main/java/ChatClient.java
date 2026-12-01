package main.java;

import java.io.BufferedReader;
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

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void connect() {

    }

    private void sendLoop() {
    }

    private void receiveLoop() {
    }

    private void close() {}
}
