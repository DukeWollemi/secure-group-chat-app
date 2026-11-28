package main.java;

import java.net.ServerSocket;
import java.net.Socket;

public interface ConnectionFactory {
    static ServerSocket createServerSocket(int port, boolean useSSL) {
        return null;
    }

    static Socket createSocket(String host, int port, boolean useSSL) {
        return null;
    }
}
