package main.java.tests;

import main.java.ChatRoom;
import main.java.ClientHandler;
import main.java.CommandRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 5, unit = TimeUnit.SECONDS) // Prevents tests from hanging if a socket blocks
class ClientHandlerTest {

    private ServerSocket serverSocket;
    private ChatRoom chatRoom;
    private ExecutorService serverExecutor;
    private CommandRegistry commandRegistry;

    @BeforeEach
    void setUp() throws IOException {
        // Port 0 automatically picks an available ephemeral port
        serverSocket = new ServerSocket(0);
        chatRoom = new ChatRoom();
        serverExecutor = Executors.newCachedThreadPool();

        serverExecutor.submit(() -> {
            try {
                while (!serverSocket.isClosed()) {
                    Socket client = serverSocket.accept();
                    serverExecutor.submit(new ClientHandler(client, chatRoom, commandRegistry));
                }
            } catch (IOException ignored) {
                // Expected when serverSocket closes in tearDown
            }
        });
    }

    @AfterEach
    void tearDown() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        serverExecutor.shutdownNow();
    }

    @Test
    void testTwoClientsChatAndQuitCleanly() throws IOException {
        try (Socket bobSocket = new Socket("localhost", serverSocket.getLocalPort());
             BufferedReader bobIn = new BufferedReader(new InputStreamReader(bobSocket.getInputStream()));
             PrintWriter bobOut = new PrintWriter(bobSocket.getOutputStream(), true);

             Socket billSocket = new Socket("localhost", serverSocket.getLocalPort());
             BufferedReader billIn = new BufferedReader(new InputStreamReader(billSocket.getInputStream()));
             PrintWriter billOut = new PrintWriter(billSocket.getOutputStream(), true)) {

            // 1. Bob joins
            assertTrue(bobIn.readLine().startsWith("Enter your name:"));
            bobOut.println("Bob");
            assertEquals("System : Bob joined the chatroom", bobIn.readLine());

            // 2. Bill joins
            assertTrue(billIn.readLine().startsWith("Enter your name:"));
            billOut.println("Bill");
            assertEquals("System : Bill joined the chatroom", billIn.readLine());
            assertEquals("System : Bill joined the chatroom", bobIn.readLine());

            // 3. Bob sends a message
            bobOut.println("Hi Bill!");
            assertEquals("Bob: Hi Bill!", bobIn.readLine());
            assertEquals("Bob: Hi Bill!", billIn.readLine());

            // 4. Bob quits
            bobOut.println("/quit");
            assertEquals("System : Bob left the chatroom", billIn.readLine());
        }
    }

    @Test
    void testRejectsEmptyUsernameAndReprompts() throws IOException {
        try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            // First prompt
            assertTrue(in.readLine().startsWith("Enter your name:"));
            out.println(""); // Send empty name

            // Server should re-prompt
            assertTrue(in.readLine().startsWith("Enter your name:"));
            out.println("Alice");

            assertEquals("System : Alice joined the chatroom", in.readLine());
        }
    }

    @Test
    void testAbruptDisconnectStillBroadcastsLeave() throws IOException {
        Socket bobSocket = new Socket("localhost", serverSocket.getLocalPort());
        BufferedReader bobIn = new BufferedReader(new InputStreamReader(bobSocket.getInputStream()));
        PrintWriter bobOut = new PrintWriter(bobSocket.getOutputStream(), true);

        Socket billSocket = new Socket("localhost", serverSocket.getLocalPort());
        BufferedReader billIn = new BufferedReader(new InputStreamReader(billSocket.getInputStream()));
        PrintWriter billOut = new PrintWriter(billSocket.getOutputStream(), true);

        // Bob joins
        bobIn.readLine();
        bobOut.println("Bob");
        bobIn.readLine();

        // Bill joins
        billIn.readLine();
        billOut.println("Bill");
        billIn.readLine();
        bobIn.readLine();

        // Bill abruptly closes his socket without typing /quit
        billSocket.close();

        // Bob should still be notified that Bill left
        assertEquals("System : Bill left the chatroom", bobIn.readLine());

        bobSocket.close();
    }
}