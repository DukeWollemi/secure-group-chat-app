package main.java.tests;

import main.java.ChatRoom;
import main.java.MessageListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChatRoomTest {
    private ChatRoom chatRoom;
    private List<String> bobMessages;
    private List<String> billMessages;
    private MessageListener bobListener;
    private MessageListener billListener;

    @BeforeEach
    void setUp() {
        chatRoom = new ChatRoom();
        bobMessages = new ArrayList<>();
        billMessages = new ArrayList<>();

        bobListener = (sender, message) -> bobMessages.add(sender + ": " + message);
        billListener = (sender, message) -> billMessages.add(sender + ": " + message);
    }

    @Test
    void testUserJoinBroadcastsToAllUsers() {
        chatRoom.join(bobListener, "Bob");
        chatRoom.join(billListener, "Bill");

        assertEquals(2, bobMessages.size());
        assertEquals("System : Bob joined the chatroom", bobMessages.get(0));
        assertEquals("System : Bill joined the chatroom", bobMessages.get(1));

        assertEquals(1, billMessages.size());
        assertEquals("System : Bill joined the chatroom", billMessages.get(0));
    }

    @Test
    void testBroadcastDeliversMessagesToEveryone() {
        chatRoom.join(bobListener, "Bob");
        chatRoom.join(billListener, "Bill");
        bobMessages.clear();
        billMessages.clear();

        chatRoom.broadcast("Bob", "Hello Bill!");

        assertEquals(1, bobMessages.size());
        assertEquals("Bob: Hello Bill!", bobMessages.get(0));
        assertEquals(1, billMessages.size());
        assertEquals("Bob: Hello Bill!", billMessages.get(0));
    }

    @Test
    void testUserLeaveRemovesUserAndNotifiesRemaining() {
        chatRoom.join(bobListener, "Bob");
        chatRoom.join(billListener, "Bill");
        bobMessages.clear();
        billMessages.clear();

        chatRoom.leave(bobListener, "Bob");

        // Bill should see Bob leave
        assertEquals(1, billMessages.size());
        assertEquals("System : Bob left the chatroom", billMessages.get(0));

        // Bob should no longer receive messages after leaving
        assertTrue(bobMessages.isEmpty());
        chatRoom.broadcast("Bill", "Are you still there?");
        assertTrue(bobMessages.isEmpty());
    }

    @Test
    void testLeaveDoesNothingIfUserWasNeverInRoom() {
        chatRoom.join(bobListener, "Bob");
        bobMessages.clear();

        chatRoom.leave(billListener, "Bill");

        assertTrue(bobMessages.isEmpty());
    }

}
