package main.java;

public class HelpCommand implements Command {
    @Override
    public void execute(ClientHandler clientHandler, String[] args) {
        clientHandler.onMessageReceived("System", "Available commands: /help, /quit");
    }
}
