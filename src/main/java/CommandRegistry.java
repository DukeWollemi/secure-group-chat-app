package main.java;

import java.util.HashMap;
import java.util.Map;

public class CommandRegistry {
    private Map<String, Command> commands = new HashMap<>();

    public void registerCommand(String commandName, Command command) {
        commands.put(commandName.toLowerCase(), command);
    }

    public void executeCommand(String commandName, ClientHandler clientHandler, String[] args) {
        Command command = commands.get(commandName.toLowerCase());
        if (command != null) {
            command.execute(clientHandler, args);
        } else {
            clientHandler.onMessageReceived("System", "Command not found: " + commandName + " /help for a list of available commands");
        }
    }
}
