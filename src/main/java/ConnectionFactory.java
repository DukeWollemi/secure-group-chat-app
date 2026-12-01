package main.java;

import java.net.ServerSocket;
import java.net.Socket;

public interface ConnectionFactory {
    ServerSocket createServerSocket(int port);
    Socket createSocket(String host, int port);
}
