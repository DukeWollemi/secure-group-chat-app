package main.java;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatServer {
    private static final int MAX_TOTAL_CONNECTIONS = 100;
    private static final int MAX_CONNECTIONS_PER_IP = 10;
    private static final int READ_TIMEOUT_MS = 30_000;

    //Variables that will be needed
    private final ConnectionFactory factory;
    private final ChatRoom chatroom;        
    private final ExecutorService executor;
    private ServerSocket serverSocket;
    //volatile shows changes made on the variable
    private volatile boolean running;
    private final CommandRegistry commandRegistry;
    private final ConcurrentMap<InetAddress, AtomicInteger> ipConnections;
    private final Semaphore connectionLimiter;

    //building the constructor for the class
    public ChatServer(ConnectionFactory factory, CommandRegistry commandRegistry){
        this.factory = factory;
        this.chatroom = new ChatRoom();
        // Fixed thread pool prevents thread-explosion memory crashes
        this.executor = Executors.newFixedThreadPool(MAX_TOTAL_CONNECTIONS);
        this.commandRegistry = commandRegistry;
        this.connectionLimiter = new Semaphore(MAX_TOTAL_CONNECTIONS);
        this.ipConnections = new ConcurrentHashMap<>();
    }

    //The server starts and accepts the connections
    public void start(String host, int port){
        try{
            serverSocket = factory.createServerSocket(host, port);
            running = true;

            System.out.println("Chat server started on the port " + port);

            while(running){
                //waits for a new client to join
                Socket clientSocket = serverSocket.accept();
                InetAddress clientIp = clientSocket.getInetAddress();
                System.out.println("New user is connected: " + clientIp);

                // Reject if this IP already has to many open connections.
                AtomicInteger ipCount = ipConnections.computeIfAbsent(clientIp, k -> new AtomicInteger(0));
                if (ipCount.incrementAndGet() > MAX_CONNECTIONS_PER_IP) {
                    releaseIpCount(clientIp, ipCount); // Decrement before rejecting
                    System.out.println("Too many connections from " + clientIp);
                    closeQuietly(clientSocket);
                    continue;
                }

                // Reject if the server has hit it's global connection cap
                if (!connectionLimiter.tryAcquire()) {
                    releaseIpCount(clientIp, ipCount); // Decrement before rejecting
                    System.out.println("Too many connections");
                    closeQuietly(clientSocket);
                    continue;
                }

                try {
                    // Disconnect idle clients automatically after 15 seconds
                    clientSocket.setSoTimeout(READ_TIMEOUT_MS);

                    ClientHandler handler = new ClientHandler(clientSocket, chatroom, commandRegistry);
                    executor.submit(() -> {
                        try {
                            handler.run();
                        } finally {
                            // Always free the slot and IP count when the client disconnects
                            connectionLimiter.release();
                            if (ipCount.decrementAndGet() <= 0) {
                                ipConnections.remove(clientIp, ipCount);
                            }
                            closeQuietly(clientSocket);
                        }
                    });
                } catch (IOException e) {
                    connectionLimiter.release();
                    ipCount.decrementAndGet();
                    closeQuietly(clientSocket);
                }
            }
        } catch (IOException e) {
            if (running) {
                System.out.println("Server error: " + e.getMessage());
            }
        } finally {
            stop();
        }
    }

    // Helper function to close the Client socket quietly
    private void closeQuietly(Socket socket){
        try{
            if (socket != null && !socket.isClosed()){
                socket.close();
            }
        } catch (IOException e){
            System.out.println("Error closing the client socket: " + e.getMessage());
        }
    }

    private void releaseIpCount(InetAddress clientIp, AtomicInteger ipCount) {
        if (ipCount.decrementAndGet() <= 0) {
            ipConnections.remove(clientIp, ipCount);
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
}
