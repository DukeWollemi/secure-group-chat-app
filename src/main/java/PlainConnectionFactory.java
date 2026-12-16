package main.java;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class PlainConnectionFactory implements ConnectionFactory{

    @Override
    public ServerSocket createServerSocket(String host, int port) throws IOException {
        return new ServerSocket(port, 50, InetAddress.getByName(host));
    }

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        return new Socket(host, port);
    }
}
