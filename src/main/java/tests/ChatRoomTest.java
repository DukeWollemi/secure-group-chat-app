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

}
