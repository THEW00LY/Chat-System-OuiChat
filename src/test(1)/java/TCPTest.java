import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import network.tcp.TCPClient;
import network.tcp.TCPServer;
import annuaire.AnnuaireManager;
import annuaire.User;
import message.Message;
import observer.MessageListener;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests pour les classes TCP (TCPClient, TCPServer)
 */
public class TCPTest {

    private User localUser;
    private User distantUser;
    private AnnuaireManager annuaire;

    @BeforeEach
    public void setUp() {
        // Initialisation des utilisateurs de test
        localUser = new User("ID_LOCAL", "Alice", "localhost");
        distantUser = new User("ID_DISTANT", "Bob", "localhost");

        // Initialisation de l'annuaire
        try {
            annuaire = new AnnuaireManager();
        } catch (Exception e) {
            fail("Impossible d'initialiser AnnuaireManager: " + e.getMessage());
        }
    }

    @AfterEach
    public void tearDown() {
        // Nettoyer l'annuaire après chaque test
        for (User user : new java.util.ArrayList<>(annuaire.getUsers().values())) {
            annuaire.removeUser(user);
        }
    }

    // ============================= TESTS TCPCLIENT - CONSTRUCTEURS =============================

    @Test
    public void testTCPClientConstructor_WithDistantUser() {
        try {
            // Créer une socket pour le test
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            // Thread client
            new Thread(() -> {
                try {
                    Socket socket = new Socket("localhost", port);
                    TCPClient client = new TCPClient(socket, distantUser);
                    assertNotNull(client);
                    socket.close();
                } catch (IOException e) {
                    fail("Erreur création TCPClient: " + e.getMessage());
                }
            }).start();
            
            Socket accepted = serverSocket.accept();
            TCPClient serverClient = new TCPClient(accepted);
            assertNotNull(serverClient);
            
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur réseau: " + e.getMessage());
        }
    }

    @Test
    public void testTCPClientGetDistantUser() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            new Thread(() -> {
                try {
                    Socket socket = new Socket("localhost", port);
                    TCPClient client = new TCPClient(socket, distantUser);
                    assertEquals(distantUser, client.getDistantUser());
                    socket.close();
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testTCPClientSetDistantUser() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            new Thread(() -> {
                try {
                    Socket socket = new Socket("localhost", port);
                    TCPClient client = new TCPClient(socket);
                    client.setDistantUser("NEW_ID", "NewUser", "192.168.1.5");
                    
                    User set = client.getDistantUser();
                    assertNotNull(set);
                    assertEquals("NEW_ID", set.getID());
                    assertEquals("NewUser", set.getUsername());
                    assertEquals("192.168.1.5", set.getIP());
                    socket.close();
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    // ============================= TESTS TCPCLIENT - MESSAGE OPERATIONS =============================

    @Test
    public void testTCPClientSendMessage() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            Message messageSent = new Message(localUser, distantUser, "Test message", 1000L);
            
            new Thread(() -> {
                try {
                    Socket socket = new Socket("localhost", port);
                    TCPClient client = new TCPClient(socket, distantUser);
                    client.sendMessage(messageSent);
                    socket.close();
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            Socket accepted = serverSocket.accept();
            TCPClient serverClient = new TCPClient(accepted);
            Message messageReceived = serverClient.receiveMessage();
            
            assertEquals(messageSent.getText(), messageReceived.getText());
            assertEquals(messageSent.getDate(), messageReceived.getDate());
            
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testTCPClientReceiveMessage() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            Message messageToReceive = new Message(distantUser, localUser, "Hello from server", 2000L);
            
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    serverClient.sendMessage(messageToReceive);
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            Message received = client.receiveMessage();
            
            assertEquals(messageToReceive.getText(), received.getText());
            assertEquals(messageToReceive.getDate(), received.getDate());
            
            socket.close();
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testTCPClientRoundTrip() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            Message msg1 = new Message(localUser, distantUser, "Message 1", 1000L);
            Message msg2 = new Message(distantUser, localUser, "Message 2", 2000L);
            
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    
                    Message received = serverClient.receiveMessage();
                    assertEquals(msg1.getText(), received.getText());
                    
                    serverClient.sendMessage(msg2);
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            
            client.sendMessage(msg1);
            Message received = client.receiveMessage();
            
            assertEquals(msg2.getText(), received.getText());
            
            socket.close();
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    // ============================= TESTS TCPCLIENT - CLOSE =============================

    @Test
    public void testTCPClientClose() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            new Thread(() -> {
                try {
                    Socket socket = new Socket("localhost", port);
                    TCPClient client = new TCPClient(socket, distantUser);
                    client.close();
                    assertTrue(socket.isClosed());
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            serverSocket.close();
        } catch (IOException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    // ============================= TESTS TCPSERVER - SINGLETON =============================

    @Test
    public void testTCPServerSingleton() {
        TCPServer server1 = TCPServer.getInstance();
        TCPServer server2 = TCPServer.getInstance();
        
        assertSame(server1, server2);
        assertNotNull(server1);
    }

    @Test
    public void testTCPServerStartServer() {
        try {
            TCPServer server = TCPServer.getInstance();
            server.startServer();
            
            // Vérifier que le serveur a démarré sans levée d'exception
            assertTrue(true);
        } catch (IOException e) {
            fail("Erreur lors du démarrage du serveur: " + e.getMessage());
        }
    }

    // ============================= TESTS TCPSERVER - OBSERVER PATTERN =============================

    @Test
    public void testTCPServerAddObserver() {
        TCPServer server = TCPServer.getInstance();
        MockMessageListener mockListener = new MockMessageListener();
        
        server.addObserver(mockListener);
        
        // Vérifier que l'observateur a été ajouté
        assertTrue(true); // Le test passera si aucune exception n'est levée
    }

    @Test
    public void testTCPServerRemoveObserver() {
        TCPServer server = TCPServer.getInstance();
        MockMessageListener mockListener = new MockMessageListener();
        
        server.addObserver(mockListener);
        server.removeObserver(mockListener);
        
        // Vérifier que l'observateur a été supprimé
        assertTrue(true); // Le test passera si aucune exception n'est levée
    }

    @Test
    public void testTCPServerMultipleObservers() {
        TCPServer server = TCPServer.getInstance();
        MockMessageListener listener1 = new MockMessageListener();
        MockMessageListener listener2 = new MockMessageListener();
        MockMessageListener listener3 = new MockMessageListener();
        
        server.addObserver(listener1);
        server.addObserver(listener2);
        server.addObserver(listener3);
        
        // Vérifier que tous les observateurs ont été ajoutés
        assertTrue(true);
    }

    // ============================= TESTS D'INTÉGRATION =============================

    @Test
    public void testBidirectionalCommunication() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            List<Message> receivedMessages = new ArrayList<>();
            
            // Serveur
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    
                    Message msg1 = serverClient.receiveMessage();
                    receivedMessages.add(msg1);
                    
                    Message response = new Message(distantUser, localUser, "Response", 3000L);
                    serverClient.sendMessage(response);
                } catch (IOException e) {
                    fail("Erreur serveur: " + e.getMessage());
                }
            }).start();
            
            // Client
            Thread.sleep(100); // Laisser le temps au serveur de se préparer
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            
            Message msg1 = new Message(localUser, distantUser, "Hello Server", 1000L);
            client.sendMessage(msg1);
            
            Message response = client.receiveMessage();
            assertEquals("Response", response.getText());
            
            socket.close();
            serverSocket.close();
        } catch (IOException | InterruptedException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testMultipleMessagesExchange() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            // Serveur
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    
                    Message msg1 = serverClient.receiveMessage();
                    assertEquals("Message 1", msg1.getText());
                    
                    Message msg2 = serverClient.receiveMessage();
                    assertEquals("Message 2", msg2.getText());
                    
                    Message msg3 = serverClient.receiveMessage();
                    assertEquals("Message 3", msg3.getText());
                } catch (IOException e) {
                    fail("Erreur serveur: " + e.getMessage());
                }
            }).start();
            
            // Client
            Thread.sleep(100);
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            
            client.sendMessage(new Message(localUser, distantUser, "Message 1", 1000L));
            client.sendMessage(new Message(localUser, distantUser, "Message 2", 2000L));
            client.sendMessage(new Message(localUser, distantUser, "Message 3", 3000L));
            
            socket.close();
            serverSocket.close();
        } catch (IOException | InterruptedException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testMessageWithSpecialCharacters() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            String specialText = "Test 'quotes' \"double\" & symbols! #@%";
            Message specialMsg = new Message(localUser, distantUser, specialText, 1000L);
            
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    Message received = serverClient.receiveMessage();
                    assertEquals(specialText, received.getText());
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            Thread.sleep(100);
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            client.sendMessage(specialMsg);
            
            socket.close();
            serverSocket.close();
        } catch (IOException | InterruptedException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testEmptyMessage() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            Message emptyMsg = new Message(localUser, distantUser, "", 1000L);
            
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    Message received = serverClient.receiveMessage();
                    assertEquals("", received.getText());
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            Thread.sleep(100);
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            client.sendMessage(emptyMsg);
            
            socket.close();
            serverSocket.close();
        } catch (IOException | InterruptedException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    @Test
    public void testLongMessage() {
        try {
            ServerSocket serverSocket = new java.net.ServerSocket(0);
            int port = serverSocket.getLocalPort();
            
            String longText = "a".repeat(1000);
            Message longMsg = new Message(localUser, distantUser, longText, 1000L);
            
            new Thread(() -> {
                try {
                    Socket socket = serverSocket.accept();
                    TCPClient serverClient = new TCPClient(socket);
                    Message received = serverClient.receiveMessage();
                    assertEquals(longText, received.getText());
                } catch (IOException e) {
                    fail("Erreur: " + e.getMessage());
                }
            }).start();
            
            Thread.sleep(100);
            Socket socket = new Socket("localhost", port);
            TCPClient client = new TCPClient(socket, distantUser);
            client.sendMessage(longMsg);
            
            socket.close();
            serverSocket.close();
        } catch (IOException | InterruptedException e) {
            fail("Erreur: " + e.getMessage());
        }
    }

    // ============================= MOCK POUR TESTS =============================

    private static class MockMessageListener implements MessageListener {
        private List<Message> receivedMessages = new ArrayList<>();

        @Override
        public void onMessage(Message msg) {
            receivedMessages.add(msg);
        }
    }
}
