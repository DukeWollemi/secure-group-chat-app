package main.java;

import java.io.IOException;

public class QuitCommand implements Command {
    @Override
    public void execute(ClientHandler clientHandler, String[] args) {
        clientHandler.onMessageReceived("System","Goodbye!");
        try {
            clientHandler.stop();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
