package main.java;

// The chat app main entry point.
public class Main {
    public static void main(String[] args) {
        ConnectionFactory factory = new PlainConnectionFactory();
        CommandRegistry commandRegistry = new CommandRegistry();
        commandRegistry.registerCommand("help", new HelpCommand());
        commandRegistry.registerCommand("quit", new QuitCommand());

        int port = 8080;
        String host = "localhost";

        ChatServer server = new ChatServer(factory, commandRegistry);
        server.start(port);
    }
}
