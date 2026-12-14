package main.java;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatRoom {
    //storing the connected users and their usernames
    private final Map<MessageListener, String> users = new ConcurrentHashMap<>();
    
    public void join(MessageListener listener, String username){
        //Joining a user in the chatroom
        users.put(listener,username);
        //broadcastin that the user successfully joined the chatroom
        broadcast("System ", username + " joined the chatroom");
    }

    public void leave(MessageListener listener, String username){
        //If the user was in the chatroom, and then they left it will announce
        if(users.remove(listener) != null){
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
