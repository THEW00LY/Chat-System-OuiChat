import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import database.Database;
import annuaire.AnnuaireManager;
import annuaire.User;
import message.Message;

import java.io.IOException;
import java.util.ArrayList;

public class DatabaseTest {

    private User user1;
    private User user2;
    private User user3;
    private Message message1;
    private Message message2;
    private Message message3;

    @BeforeEach
    public void setUp() {
        user1 = new User("ID_USER_1", "Alice", "192.168.1.1");
        user2 = new User("ID_USER_2", "Bob", "192.168.1.2");
        user3 = new User("ID_USER_3", "Charlie", "192.168.1.3");

        message1 = new Message(user1, user2, "Bonjour Bob", 1000L);
        message2 = new Message(user2, user1, "Salut Alice", 2000L);
        message3 = new Message(user1, user3, "Coucou Charlie", 3000L);

        Database.databaseInit();
    }

    @AfterEach
    public void tearDown() {
        Database.removeDB();
    }

    @Test
    public void testInsertMessage_ValidMessage() {
        Database.insertMessage(message1);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(1, messages.size());
        assertEquals("Bonjour Bob", messages.get(0).getText());
    }

    @Test
    public void testInsertMessage_MultipleMessages() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);
        Database.insertMessage(message3);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(3, messages.size());
    }

    @Test
    public void testInsertMessage_DatePreserved() {
        Database.insertMessage(message1);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(1000L, messages.get(0).getDate());
    }

    @Test
    public void testInsertMessage_LongText() {
        String longText = "a".repeat(300);
        Message longMessage = new Message(user1, user2, longText, 1000L);

        Database.insertMessage(longMessage);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(1, messages.size());
        assertEquals(longText, messages.get(0).getText());
    }

    @Test
    public void testInsertMessage_SpecialCharacters() {
        Message specialMessage = new Message(user1, user2, "Test 'special' \"chars\" & symbols!", 1000L);

        Database.insertMessage(specialMessage);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(1, messages.size());
        assertEquals("Test 'special' \"chars\" & symbols!", messages.get(0).getText());
    }

    @Test
    public void testDeleteMessage_ExistingMessage() {
        Database.insertMessage(message1);
        assertEquals(1, Database.getAllMessageWithUser(null).size());

        Database.deleteMessage(message1);

        assertEquals(0, Database.getAllMessageWithUser(null).size());
    }

    @Test
    public void testDeleteMessage_NonExistentMessage() {
        assertDoesNotThrow(() -> Database.deleteMessage(message1));
    }

    @Test
    public void testDeleteMessage_PartialDeletion() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);
        Database.insertMessage(message3);

        Database.deleteMessage(message1);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(2, messages.size());
        assertFalse(messages.stream().anyMatch(m -> m.getText().equals("Bonjour Bob")));
    }

    @Test
    public void testDeleteMessage_CorrectIDMatching() {
        Database.insertMessage(message1);
        Database.insertMessage(message3);

        Database.deleteMessage(message1);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(1, messages.size());
        assertEquals("Coucou Charlie", messages.get(0).getText());
    }

    @Test
    public void testGetAllMessageWithUser_AllMessages() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);
        Database.insertMessage(message3);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(3, messages.size());
    }

    @Test
    public void testGetAllMessageWithUser_SpecificUser() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);
        Database.insertMessage(message3);

        ArrayList<Message> messagesWithUser2 = Database.getAllMessageWithUser(user2);
        assertEquals(2, messagesWithUser2.size());
    }

    @Test
    public void testGetAllMessageWithUser_BothDirections() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);

        ArrayList<Message> messagesWithUser1 = Database.getAllMessageWithUser(user1);
        assertEquals(2, messagesWithUser1.size());
    }

    @Test
    public void testGetAllMessageWithUser_EmptyList() {
        Database.insertMessage(message1);

        ArrayList<Message> messagesWithUser3 = Database.getAllMessageWithUser(user3);
        assertEquals(0, messagesWithUser3.size());
    }

    @Test
    public void testGetAllMessageWithUser_EmptyDatabase() {
        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(0, messages.size());
    }

    @Test
    public void testGetAllMessageWithUser_ReturnType() {
        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertNotNull(messages);
        assertTrue(messages instanceof ArrayList);
    }

    @Test
    public void testGetAllMessageWithUser_FiltereDatabaseyID() throws IOException {
        AnnuaireManager annuaire = AnnuaireManager.getInstance();
        annuaire.addUser(user1);
        annuaire.addUser(user2);
        annuaire.addUser(user3);

        Database.insertMessage(message1);
        Database.insertMessage(message2);
        Database.insertMessage(message3);

        ArrayList<Message> messagesWithUser2 = Database.getAllMessageWithUser(user2);

        for (Message msg : messagesWithUser2) {
            assertNotNull(msg.getSender());
            assertNotNull(msg.getReceiver());
            boolean isSender = msg.getSender().getID().equals(user2.getID());
            boolean isReceiver = msg.getReceiver().getID().equals(user2.getID());
            assertTrue(isSender || isReceiver);
        }
    }

    @Test
    public void testRemoveDatabase_NonExistentFile() {
        Database.removeDB();
        Database.removeDB();

        assertDoesNotThrow(() -> Database.removeDB());
    }

    @Test
    public void testCompleteCycle() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);
        assertEquals(2, Database.getAllMessageWithUser(null).size());

        ArrayList<Message> messages = Database.getAllMessageWithUser(user1);
        assertEquals(2, messages.size());

        Database.deleteMessage(message1);
        assertEquals(1, Database.getAllMessageWithUser(null).size());
    }

    @Test
    public void testDataPersistence() {
        Database.insertMessage(message1);
        Database.insertMessage(message2);

        ArrayList<Message> messagesBefore = Database.getAllMessageWithUser(null);
        int countBefore = messagesBefore.size();

        ArrayList<Message> messagesAfter = Database.getAllMessageWithUser(null);
        int countAfter = messagesAfter.size();

        assertEquals(countBefore, countAfter);
        assertEquals(2, countAfter);
    }

    @Test
    public void testMultipleMessagesFromSamePair() {
        Message msg1 = new Message(user1, user2, "Message 1", 1000L);
        Message msg2 = new Message(user1, user2, "Message 2", 2000L);
        Message msg3 = new Message(user1, user2, "Message 3", 3000L);

        Database.insertMessage(msg1);
        Database.insertMessage(msg2);
        Database.insertMessage(msg3);

        ArrayList<Message> messages = Database.getAllMessageWithUser(user1);
        assertEquals(3, messages.size());
    }

    @Test
    public void testSelectiveDeletion() {
        Message msg1 = new Message(user1, user2, "Hello", 1000L);
        Message msg2 = new Message(user1, user2, "Hello", 2000L);

        Database.insertMessage(msg1);
        Database.insertMessage(msg2);

        Database.deleteMessage(msg1);

        ArrayList<Message> messages = Database.getAllMessageWithUser(null);
        assertEquals(1, messages.size());
        assertEquals(2000L, messages.get(0).getDate());
    }

    @Test
    public void testGetAllMessageWithUser_UserMatching() {
        Database.insertMessage(message1);

        User sameUserDifferentInstance = new User("ID_USER_2", "Bob", "192.168.1.2");
        ArrayList<Message> messages = Database.getAllMessageWithUser(sameUserDifferentInstance);

        assertEquals(1, messages.size());
    }
}
