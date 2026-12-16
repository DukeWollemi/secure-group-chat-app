package main.java;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class SecureConnectionFactory implements ConnectionFactory {
    @Override
    public ServerSocket createServerSocket(String host, int port) throws IOException {
        return SSLServerSocketFactory.getDefault().createServerSocket(port, 50, InetAddress.getByName(host));
    }

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        return SSLSocketFactory.getDefault().createSocket(host, port);
    }
}
