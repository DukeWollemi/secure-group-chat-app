package main.java;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements MessageListener, Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String username;

    ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
       try {
           in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
           out = new PrintWriter(socket.getOutputStream(), true);
       } catch (IOException e) {
           e.printStackTrace();
       }
    }

    @Override
    public void onMessageReceived(String sender, String message) {
    }

    private void promptForName() {

    }

    private void readLoop() {

    }

    private void handleLine(String line) {
    }

    private void disconnect() {

    }
}
