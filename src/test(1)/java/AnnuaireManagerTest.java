import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import annuaire.AnnuaireManager;
import annuaire.User;
import observer.AnnuaireObserver;

/**
 * Tests pour la classe AnnuaireManager
 * Vérifie le fonctionnement de la gestion de l'annuaire d'utilisateurs
 */
public class AnnuaireManagerTest {

    private AnnuaireManager annuaire;

    @BeforeEach
    public void setUp() throws IOException{
        annuaire = new AnnuaireManager();
    }

    // ============================= TESTS AJOUT D'UTILISATEURS =============================

    @Test
    public void testAddUser_SingleUser() {
       User user = new User("ID001", "Alice", "192.168.1.1");
        
        annuaire.addUser(user);
        
        assertEquals(1, annuaire.getUsers().size());
        assertTrue(annuaire.containsUsername("Alice"));
        assertNotNull(annuaire.getUserByUsername("Alice"));
    }

    @Test
    public void testAddUser_MultipleUsers() {
        User user1 = new User("ID001", "Alice", "192.168.1.1");
        User user2 = new User("ID002", "Bob", "192.168.1.2");
        User user3 = new User("ID003", "Charlie", "192.168.1.3");
        
        annuaire.addUser(user1);
        annuaire.addUser(user2);
        annuaire.addUser(user3);
        
        assertEquals(3, annuaire.getUsers().size());
        assertTrue(annuaire.containsUsername("Alice"));
        assertTrue(annuaire.containsUsername("Bob"));
        assertTrue(annuaire.containsUsername("Charlie"));
    }

    @Test
    public void testAddUser_DuplicateID() {
        User user1 = new User("ID001", "Alice", "192.168.1.1");
        User user2 = new User("ID001", "AliceV2", "192.168.1.5");
        
        annuaire.addUser(user1);
        annuaire.addUser(user2);
        
        assertEquals(1, annuaire.getUsers().size());
        assertEquals("AliceV2", annuaire.getUserByID("ID001").getUsername());
    }

    // ============================= TESTS SUPPRESSION D'UTILISATEURS =============================

    @Test
    public void testRemoveUser_ExistingUser() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertEquals(1, annuaire.getUsers().size());
        
        annuaire.removeUser(user);
        
        assertEquals(0, annuaire.getUsers().size());
        assertFalse(annuaire.containsUsername("Alice"));
    }

    @Test
    public void testRemoveUser_EmptyAnnuaire() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        
        // Devrait ne pas lever d'exception
        annuaire.removeUser(user);
        
        assertEquals(0, annuaire.getUsers().size());
    }

    @Test
    public void testRemoveUser_PartialRemoval() {
        User user1 = new User("ID001", "Alice", "192.168.1.1");
        User user2 = new User("ID002", "Bob", "192.168.1.2");
        User user3 = new User("ID003", "Charlie", "192.168.1.3");
        
        annuaire.addUser(user1);
        annuaire.addUser(user2);
        annuaire.addUser(user3);
        
        annuaire.removeUser(user1);
        
        assertEquals(2, annuaire.getUsers().size());
        assertFalse(annuaire.containsUsername("Alice"));
        assertTrue(annuaire.containsUsername("Bob"));
        assertTrue(annuaire.containsUsername("Charlie"));
    }

    // ============================= TESTS GETTERS ID =============================

    @Test
    public void testGetIDByUsername_Found() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        String id = annuaire.getIDByUsername("Alice");
        
        assertEquals("ID001", id);
    }

    @Test
    public void testGetIDByUsername_NotFound() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        String id = annuaire.getIDByUsername("NonExistent");
        
        assertEquals("ERROR", id);
    }

    @Test
    public void testGetIDByUsername_EmptyAnnuaire() {
        String id = annuaire.getIDByUsername("Alice");
        
        assertEquals("ERROR", id);
    }

    @Test
    public void testGetID_Local() {
        String id = annuaire.getID();
        
        assertNotNull(id);
        assertFalse(id.isEmpty());
    }

    // ============================= TESTS GETTERS IP =============================

    @Test
    public void testGetIPByUsername_Found() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        String ip = annuaire.getIPByUsername("Alice");
        
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void testGetIPByUsername_NotFound() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        String ip = annuaire.getIPByUsername("NonExistent");
        
        assertEquals("ERROR", ip);
    }

    @Test
    public void testGetIPByUsername_EmptyAnnuaire() {
        String ip = annuaire.getIPByUsername("Alice");
        
        assertEquals("ERROR", ip);
    }

    @Test
    public void testGetUserIP_Local() {
        String ip = annuaire.getUserIP();
        
        assertNotNull(ip);
        assertFalse(ip.isEmpty());
    }

    // ============================= TESTS GETTERS USER =============================

    @Test
    public void testGetUserByUsername_Found() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        User retrieved = annuaire.getUserByUsername("Alice");
        
        assertNotNull(retrieved);
        assertEquals("Alice", retrieved.getUsername());
        assertEquals("ID001", retrieved.getID());
        assertEquals("192.168.1.1", retrieved.getIP());
    }

    @Test
    public void testGetUserByUsername_NotFound() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        User retrieved = annuaire.getUserByUsername("NonExistent");
        
        assertNull(retrieved);
    }

    @Test
    public void testGetUserByID_Found() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        User retrieved = annuaire.getUserByID("ID001");
        
        assertNotNull(retrieved);
        assertEquals("Alice", retrieved.getUsername());
    }

    @Test
    public void testGetUserByID_NotFound() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        User retrieved = annuaire.getUserByID("NonExistentID");
        
        assertNull(retrieved);
    }

    @Test
    public void testGetUserByID_EmptyAnnuaire() {
        User retrieved = annuaire.getUserByID("ID001");
        
        assertNull(retrieved);
    }

    // ============================= TESTS GETTERS USERNAME =============================

    @Test
    @DisplayName("Récupérer le propre username")
    public void testGetUsername_Local() {
        String username = annuaire.getUsername();
        
        assertNotNull(username);
        assertFalse(username.isEmpty());
    }

    @Test
    public void testSetUsername() {
        String oldUsername = annuaire.getUsername();
        String newUsername = "NewUsername";
        
        annuaire.setUsername(newUsername);
        
        assertEquals(newUsername, annuaire.getUsername());
        assertNotEquals(oldUsername, annuaire.getUsername());
    }

    @Test
    public void testGetDefaultUserName() {
        String defaultName = annuaire.getDefaultUserName();
        
        assertNotNull(defaultName);
        assertTrue(defaultName.startsWith("user-"));
        assertTrue(defaultName.contains(annuaire.getID()));
    }

    // ============================= TESTS CONTAINS USERNAME =============================

    @Test
    public void testContainsUsername_Exists() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertTrue(annuaire.containsUsername("Alice"));
    }

    @Test
    public void testContainsUsername_NotExists() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertFalse(annuaire.containsUsername("Bob"));
    }

    @Test
    public void testContainsUsername_EmptyAnnuaire() {
        assertFalse(annuaire.containsUsername("Alice"));
    }

    @Test
    public void testContainsUsername_CaseSensitive() {
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertTrue(annuaire.containsUsername("Alice"));
        assertFalse(annuaire.containsUsername("alice"));
        assertFalse(annuaire.containsUsername("ALICE"));
    }

    // ============================= TESTS GETTERS MAP =============================

    @Test
    public void testGetUsers_Empty() {
        assertEquals(0, annuaire.getUsers().size());
        assertTrue(annuaire.getUsers().isEmpty());
    }

    @Test
    public void testGetUsers_Multiple() {
        User user1 = new User("ID001", "Alice", "192.168.1.1");
        User user2 = new User("ID002", "Bob", "192.168.1.2");
        
        annuaire.addUser(user1);
        annuaire.addUser(user2);
        
        assertEquals(2, annuaire.getUsers().size());
        assertTrue(annuaire.getUsers().containsKey("ID001"));
        assertTrue(annuaire.getUsers().containsKey("ID002"));
    }

    // ============================= TESTS SINGLETON =============================

    @Test
    public void testSingleton_SameInstance() {
        AnnuaireManager instance1 = AnnuaireManager.getInstance();
        AnnuaireManager instance2 = AnnuaireManager.getInstance();
        
        assertSame(instance1, instance2);
    }

    // ============================= TESTS OBSERVER =============================

    @Test
    public void testAddObserver() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        
        annuaire.addObserver(observer);
        
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertTrue(observer.wasNotified());
    }

    @Test
    public void testRemoveObserver() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        
        annuaire.addObserver(observer);
        annuaire.removeObserver(observer);
        
        observer.reset();
        
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertFalse(observer.wasNotified());
    }

    @Test
    public void testNotifyObservers_OnAdd() {
        MockAnnuaireObserver observer1 = new MockAnnuaireObserver();
        MockAnnuaireObserver observer2 = new MockAnnuaireObserver();
        
        annuaire.addObserver(observer1);
        annuaire.addObserver(observer2);
        
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        
        assertTrue(observer1.wasNotified());
        assertTrue(observer2.wasNotified());
    }

    @Test
    public void testNotifyObservers_OnRemove() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        annuaire.addObserver(observer);
        
        User user = new User("ID001", "Alice", "192.168.1.1");
        annuaire.addUser(user);
        observer.reset();
        
        annuaire.removeUser(user);
        
        assertTrue(observer.wasNotified());
    }

    @Test
    public void testNotifyObservers_OnUsernameChange() {
        MockAnnuaireObserver observer = new MockAnnuaireObserver();
        annuaire.addObserver(observer);
        
        annuaire.setUsername("NewName");
        
        assertTrue(observer.wasNotified());
    }


    private static class MockAnnuaireObserver implements AnnuaireObserver {
        private boolean notified = false;

        @Override
        public void onAnnuaireUpdated() {
            notified = true;
        }

        public boolean wasNotified() {
            return notified;
        }

        public void reset() {
            notified = false;
        }
    }
}
