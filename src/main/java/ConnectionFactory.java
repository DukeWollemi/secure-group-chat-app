package main.java;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public interface ConnectionFactory {
    ServerSocket createServerSocket(String host, int port) throws IOException;
    Socket createSocket(String host, int port) throws IOException;
}
