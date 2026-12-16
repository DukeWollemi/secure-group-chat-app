package main.java;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatRoom {
    //storing the connected users and their usernames
    private final Map<MessageListener, String> users = new ConcurrentHashMap<>();
    private final Set<String> activeUserNames = new HashSet<>();

    public boolean join(MessageListener listener, String username){
        synchronized (activeUserNames) {
            String normalized = username.toLowerCase();
            if (activeUserNames.contains(normalized)) {
                return false;
            }
            activeUserNames.add(normalized);
            //Joining a user in the chatroom
            users.put(listener, username);
        }
        //broadcastin that the user successfully joined the chatroom
        broadcast("System ", username + " joined the chatroom");
        return true;
    }

    public void leave(MessageListener listener, String username){
        //If the user was in the chatroom, and then they left it will announce
        boolean removed;
        synchronized (activeUserNames) {
            removed = (users.remove(listener) != null);
            if (removed && username != null) {
                activeUserNames.remove(username.toLowerCase());
            }
        }

        if (removed) {
            broadcast("System ", username + " left the chatroom");
        }
    }

    public void broadcast(String sender, String message){
        //Shows the messages between users in the chatroom
        for (MessageListener listener : users.keySet()){
            listener.onMessageReceived(sender,message);
        }
    }
}
