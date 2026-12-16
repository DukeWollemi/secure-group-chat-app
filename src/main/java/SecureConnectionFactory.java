package main.java;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.GeneralSecurityException;
import javax.net.ssl.SSLContext;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;

public class SecureConnectionFactory implements ConnectionFactory {
    
    //A variable for the password we will need to access keystore or truststore
    private final String password;

    //The constructor so it can receive the password
    public SecureConnectionFactory(String password){
        this.password =password;
    }

    //Made changes to create a secure server socket with SSL/TLS
    @Override
    public ServerSocket createServerSocket(int port) throws IOException {
        try{
            //Creating an object for KeyStore with PKCS12 format
            KeyStore keyStore = KeyStore.getInstance("PKCS12");

            //Following it will open the server keystore file which contains the server's private key
            //and certificate
            try(FileInputStream file = new FileInputStream("src/main/java/certificates/server-keystore.p12")){
                //We load the keystore with the password given
                keyStore.load(file, password.toCharArray());
            }

            //Creating a KeyManagerFactory with Java's default algorithm
            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());

            //It gives the KeyManager access to server's private key and certificates to establish TSL connection
            kmf.init(keyStore, password.toCharArray());

            //SSLContext to configure TLS communication
            SSLContext context = SSLContext.getInstance("TLS");

            //Initialising the context with server's KeyManagers, and the remaining parameters return Java's default configurations
            context.init(kmf.getKeyManagers(),null, null);

            //Creating a safe server pocket which listens to the given port
            SSLServerSocket serverSocket = (SSLServerSocket) context.getServerSocketFactory().createServerSocket(port);

            //Allows modern TLS protocols for the communication
            serverSocket.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});

            //Returning the secure server socket to the ChatServer
            return serverSocket;

        } catch (GeneralSecurityException e){
            //Converting the security error into an IO Exception
            throw new IOException("TLS server setup failed", e);
        }
    }

    //Now we create a secure client socket with SSL/TLS
    @Override
    public Socket createSocket(String host, int port) throws IOException {
        try{
            //We an object from KeyStore, for the client's truststore
            KeyStore trustStore = KeyStore.getInstance("PKCS12");

            //Opening the truststore which contains the trusted server certificate
            try(FileInputStream file = new FileInputStream("src/main/java/certificates/client-truststore.p12")){
                //Truststore loads with the given password
                trustStore.load(file, password.toCharArray());
            }

            //Make a TrustManagerFactory using Java's default algorithm
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());

            //Tells which certificates the client can trust
            tmf.init(trustStore);

            //Makes an SSLContext for the client's TLS connection
            SSLContext context = SSLContext.getInstance("TLS");

            //Initialise the context with the client's TrustManagers and allows the client to verify the server's certificates
            context.init(null, tmf.getTrustManagers(), null);

            //Now we create a secure client socket and connects it to the server
            SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket(host,port);
            try{
                //Allows modern TLS protocols for the communication
                socket.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});

                //Get the current parameters of SSL/TLS
                SSLParameters parameters = socket.getSSLParameters();

                //Enables hostname verification to check that the server's certificate matches the address used by the client
                parameters.setEndpointIdentificationAlgorithm("HTTPS");

                //Apply the new security parameters to the socket
                socket.setSSLParameters(parameters);

                //Starting the TLS handshake to verify the identity of the server and establish the encryption before we exchange
                //chat messages
                socket.startHandshake();

                //Informs that the safe connection was successful
                System.out.println("Secure connection has been established!");

                //Informs the negotiated TLS protocols that took place in the handshake
                System.out.println("Protocol: " + socket.getSession().getProtocol());

                //Shows the cipher suite thats used to protect the communication
                System.out.println("Cipher suite: " + socket.getSession().getCipherSuite());

                //We return the secure socket to ChatClient
                return socket;
                
            } catch(IOException | RuntimeException e){
            //The socket closes if the secure connection fails
            socket.close();

            //Send the error to the calling class
            throw e;
            }
        } catch(GeneralSecurityException e){
            //Converting the security error into an IOException
            throw new IOException("TLS client setup has failed", e);
        }
    }
}