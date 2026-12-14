package main.java;

import java.io.IOException;

public interface Command {
    void execute(ClientHandler clientHandler, String[] args);
}

