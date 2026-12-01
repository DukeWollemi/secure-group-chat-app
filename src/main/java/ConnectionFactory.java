package main.java;

import java.net.ServerSocket;
import java.net.Socket;

public interface ConnectionFactory {
    ServerSocket createServerSocket(int port, boolean useSSL);

    Socket createSocket(String host, int port, boolean useSSL);
}
