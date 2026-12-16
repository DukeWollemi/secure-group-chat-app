package main.java;

import java.util.Arrays;

// The chat app main entry point.
public class Main {
    public static void main(String[] args) {
        ConnectionFactory factory = new PlainConnectionFactory();
        CommandRegistry commandRegistry = new CommandRegistry();
        commandRegistry.registerCommand("help", new HelpCommand());
        commandRegistry.registerCommand("quit", new QuitCommand());

        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;

        ChatServer server = new ChatServer(factory, commandRegistry);
        server.start(host, port);
    }
}
