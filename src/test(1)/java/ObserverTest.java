import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import observer.MessageListener;
import observer.AnnuaireObserver;
import message.Message;
import annuaire.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests pour les interfaces observer
 */
public class ObserverTest {

    private User sender;
    private User receiver;

    @BeforeEach
    public void setUp() {
        sender = new User("ID1", "Alice", "192.168.1.1");
        receiver = new User("ID2", "Bob", "192.168.1.2");
    }

    // ============================= TESTS MESSAGELISTENER =============================

    @Test
    public void testMessageListenerReceivesMessage() {
        MockMessageListener listener = new MockMessageListener();
        Message msg = new Message(sender, receiver, "Hello!", 1000L);
        
        listener.onMessage(msg);
        
        assertEquals(1, listener.getReceivedMessages().size());
        assertEquals(msg, listener.getReceivedMessages().get(0));
    }

    @Test
    public void testMessageListenerReceivesMultipleMessages() {
        MockMessageListener listener = new MockMessageListener();
        Message msg1 = new Message(sender, receiver, "Message 1", 1000L);
        Message msg2 = new Message(sender, receiver, "Message 2", 2000L);
        Message msg3 = new Message(sender, receiver, "Message 3", 3000L);
        
        listener.onMessage(msg1);
        listener.onMessage(msg2);
        listener.onMessage(msg3);
        
        assertEquals(3, listener.getReceivedMessages().size());
        assertEquals("Message 1", listener.getReceivedMessages().get(0).getText());
        assertEquals("Message 2", listener.getReceivedMessages().get(1).getText());
        assertEquals("Message 3", listener.getReceivedMessages().get(2).getText());
    }

    @Test
    public void testMessageListenerWithEmptyMessage() {
        MockMessageListener listener = new MockMessageListener();
        Message emptyMsg = new Message(sender, receiver, "", 1000L);
        
        listener.onMessage(emptyMsg);
        
        assertEquals(1, listener.getReceivedMessages().size());
        assertEquals("", listener.getReceivedMessages().get(0).getText());
    }

    @Test
    public void testMessageListenerWithSpecialCharacters() {
        MockMessageListener listener = new MockMessageListener();
        String specialText = "Test 'quotes' \"double\" & symbols! #@%";
        Message msg = new Message(sender, receiver, specialText, 1000L);
        
        listener.onMessage(msg);
        
        assertEquals(1, listener.getReceivedMessages().size());
        assertEquals(specialText, listener.getReceivedMessages().get(0).getText());
    }

    @Test
    public void testMultipleMessageListeners() {
        MockMessageListener listener1 = new MockMessageListener();
        MockMessageListener listener2 = new MockMessageListener();
        Message msg = new Message(sender, receiver, "Broadcast", 1000L);
        
        listener1.onMessage(msg);
        listener2.onMessage(msg);
        
        assertEquals(1, listener1.getReceivedMessages().size());
        assertEquals(1, listener2.getReceivedMessages().size());
        assertEquals(msg, listener1.getReceivedMessages().get(0));
        assertEquals(msg, listener2.getReceivedMessages().get(0));
    }

    // ============================= TESTS ANNUAIREOBSERVER =============================

    @Test
    public void testAnnuaireObserverNotification() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        
        observer.onAnnuaireUpdated();
        
        assertEquals(1, observer.getUpdateCount());
    }

    @Test
    public void testAnnuaireObserverMultipleNotifications() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        
        observer.onAnnuaireUpdated();
        observer.onAnnuaireUpdated();
        observer.onAnnuaireUpdated();
        
        assertEquals(3, observer.getUpdateCount());
    }

    @Test
    public void testAnnuaireObserverNotified() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        
        observer.onAnnuaireUpdated();
        
        assertTrue(observer.wasNotified());
    }

    @Test
    public void testMultipleAnnuaireObservers() {
        MockAnnuaireObserver observer1 = new MockAnnuaireObserver();
        MockAnnuaireObserver observer2 = new MockAnnuaireObserver();
        MockAnnuaireObserver observer3 = new MockAnnuaireObserver();
        
        observer1.onAnnuaireUpdated();
        observer2.onAnnuaireUpdated();
        observer3.onAnnuaireUpdated();
        
        assertEquals(1, observer1.getUpdateCount());
        assertEquals(1, observer2.getUpdateCount());
        assertEquals(1, observer3.getUpdateCount());
    }

    @Test
    public void testAnnuaireObserverResetNotification() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        
        observer.onAnnuaireUpdated();
        assertEquals(1, observer.getUpdateCount());
        
        observer.resetCount();
        assertEquals(0, observer.getUpdateCount());
        
        observer.onAnnuaireUpdated();
        assertEquals(1, observer.getUpdateCount());
    }

    // ============================= MOCKS =============================

    private static class MockMessageListener implements MessageListener {
        private List<Message> receivedMessages = new ArrayList<>();

        @Override
        public void onMessage(Message msg) {
            receivedMessages.add(msg);
        }

        public List<Message> getReceivedMessages() {
            return receivedMessages;
        }
    }

    private static class MockAnnuaireObserver implements AnnuaireObserver {
        private int updateCount = 0;

        @Override
        public void onAnnuaireUpdated() {
            updateCount++;
        }

        public int getUpdateCount() {
            return updateCount;
        }

        public boolean wasNotified() {
            return updateCount > 0;
        }

        public void resetCount() {
            updateCount = 0;
        }
    }
}
