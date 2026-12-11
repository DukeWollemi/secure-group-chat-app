package main.java;

// The chat app main entry point.
public class Main {
    public static void main(String[] args) {
        ConnectionFactory factory = new PlainConnectionFactory();
        int port = 8080;
        String host = "localhost";

        ChatServer server = new ChatServer(factory);
        server.start(port);

        ChatClient client = new ChatClient("host", port, factory);

        client.start();
    }
}
