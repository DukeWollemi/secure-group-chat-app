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
        serverSocket = new ServerSocket(8089);
        serverSocket.setReuseAddress(true);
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

    @Test
    void testVulnerability_MessageFloodingIsUnrestricted() throws IOException {
        try (Socket attackerSocket = new Socket("localhost", serverSocket.getLocalPort());
             BufferedReader attackerIn = new BufferedReader(new InputStreamReader(attackerSocket.getInputStream()));
             PrintWriter attackerOut = new PrintWriter(attackerSocket.getOutputStream(), true);

             Socket victimSocket = new Socket("localhost", serverSocket.getLocalPort());
             BufferedReader victimIn = new BufferedReader(new InputStreamReader(victimSocket.getInputStream()));
             PrintWriter victimOut = new PrintWriter(victimSocket.getOutputStream(), true)) {

            // Setup attacker and victim
            attackerIn.readLine();
            attackerOut.println("Attacker");
            attackerIn.readLine();

            victimIn.readLine();
            victimOut.println("Victim");
            victimIn.readLine();
            attackerIn.readLine();

            // Attacker floods 100 messages instantaneously
            int spamCount = 100;
            for (int i = 0; i < spamCount; i++) {
                attackerOut.println("SPAM " + i);
            }

            // Vulnerability proven: Victim is forced to receive all 100 spam messages immediately
            for (int i = 0; i < spamCount; i++) {
                assertEquals("Attacker: SPAM " + i, victimIn.readLine());
            }
        }
    }

    @Test
    void testVulnerability_OversizedPayloadAccepted() throws IOException {
        try (Socket attackerSocket = new Socket("localhost", serverSocket.getLocalPort());
             BufferedReader attackerIn = new BufferedReader(new InputStreamReader(attackerSocket.getInputStream()));
             PrintWriter attackerOut = new PrintWriter(attackerSocket.getOutputStream(), true)) {

            assertTrue(attackerIn.readLine().startsWith("Enter your name:"));
            attackerOut.println("Attacker");
            assertEquals("System : Attacker joined the chatroom", attackerIn.readLine());

            // Send a massive 100,000-character message
            String hugePayload = "A".repeat(100_000);
            attackerOut.println(hugePayload);

            // Vulnerability proven: Server echoes the entire 100KB payload instead of rejecting it
            assertEquals("Attacker: " + hugePayload, attackerIn.readLine());
        }
    }

}