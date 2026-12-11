package main.java;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {
    //Variables that will be needed
    private final ConnectionFactory factory;
    private final ChatRoom chatroom;        
    private final ExecutorService executor;
    private ServerSocket serverSocket;
    //volatile shows changes made on the variable
    private volatile boolean running;

    //building the constructor for the class
    public ChatServer(ConnectionFactory factory){
        this.factory = factory;
        this.chatroom = new ChatRoom();
        this.executor = Executors.newCachedThreadPool();
    }

    //The server starts and accepts the connections
    public void start(int port){
        try{
            serverSocket = factory.createServerSocket(port);
            running = true;

            System.out.println("Chat server started on the port " + port);

            while(running){
                //waits for a new client to join
                Socket clientSocket = serverSocket.accept();
                System.out.println("New user is connected: " + clientSocket.getInetAddress());
                
                //ClientHandler needs a chatroom, so that it can connect the client to the chatroom
                ClientHandler handler = new ClientHandler(clientSocket, chatroom);

                executor.submit(handler);
            }
        } catch (IOException e){
            if (running){
                System.out.println("Server error: " + e.getMessage());
            }
        } finally {
            stop();
        }
    }

    public void stop(){
        running = false;

        try{
            if (serverSocket != null && !serverSocket.isClosed()){
                serverSocket.close();
            }
        } catch (IOException e){
            System.out.println("Error closing the server: " + e.getMessage());
        }

        executor.shutdown();
        System.out.println("Chat Server has Stopped.");
    }

    public static void main(String[] args){
        int port = 8080;
        ConnectionFactory factory = new PlainConnectionFactory();
        ChatServer server = new ChatServer(factory);
        server.start(port);
    }
}
