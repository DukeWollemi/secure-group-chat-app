package main.java;

import java.io.BufferedReader;
import java.io.PrintWriter;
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
}
