import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import network.udp.UDPManager;
import annuaire.AnnuaireManager;
import annuaire.User;

/**
 * Tests pour les classes UDP (UDPManager, UDPSender, UDPReceiver)
 */
public class UDPTest{

    private User distantUser1;
    private User distantUser2;
    private User distantUser3;
    private AnnuaireManager annuaire;

    @BeforeEach
    public void setUp() {
        new User("ID_LOCAL", "Alice", "192.168.1.1");
        distantUser1 = new User("ID_DISTANT_1", "Bob", "192.168.1.2");
        distantUser2 = new User("ID_DISTANT_2", "Charlie", "192.168.1.3");
        distantUser3 = new User("ID_DISTANT_3", "David", "192.168.1.4");

        try {
            annuaire = new AnnuaireManager();
        } catch (Exception e) {
            fail("Impossible d'initialiser AnnuaireManager: " + e.getMessage());
        }
    }

    @AfterEach
    public void tearDown() {
        for (User user : new java.util.ArrayList<>(annuaire.getUsers().values())) {
            annuaire.removeUser(user);
        }
    }

    @Test
    public void testCommandManager_JoinAddsUser() throws IOException {
        String command = "[JOIN] ID_DISTANT_1 Bob 192.168.1.2";

        assertEquals(0, annuaire.getUsers().size());
        UDPManager.commandManager(command, annuaire);
        assertEquals(1, annuaire.getUsers().size());
        assertTrue(annuaire.containsUsername("Bob"));
    }

    @Test
    public void testCommandManager_JoinCreatesCorrectUser() throws IOException {
        UDPManager.commandManager("[JOIN] ID_DISTANT_1 Bob 192.168.1.2", annuaire);

        User bob = annuaire.getUserByUsername("Bob");
        assertNotNull(bob);
        assertEquals("ID_DISTANT_1", bob.getID());
        assertEquals("Bob", bob.getUsername());
        assertEquals("192.168.1.2", bob.getIP());
    }

    @Test
    public void testCommandManager_JoinWithMultipleSpaces() throws IOException {
        UDPManager.commandManager("[JOIN]   ID_DISTANT_1   Bob   192.168.1.2", annuaire);
        assertTrue(annuaire.containsUsername("Bob"));
    }

    @Test
    public void testCommandManager_JoinRespondAddsUser() throws IOException {
        UDPManager.commandManager("[JOIN-RESPOND] ID_DISTANT_1 Bob 192.168.1.2", annuaire);
        assertTrue(annuaire.containsUsername("Bob"));
    }

    @Test
    public void testCommandManager_JoinRespondNoDuplicate() throws IOException {
        annuaire.addUser(distantUser1);
        int sizeBefore = annuaire.getUsers().size();

        UDPManager.commandManager("[JOIN-RESPOND] ID_DISTANT_1 Bob 192.168.1.2", annuaire);

        assertEquals(sizeBefore, annuaire.getUsers().size());
    }

    @Test
    public void testCommandManager_UsernameChangeUpdatesName() throws IOException {
        annuaire.addUser(distantUser1);
        UDPManager.commandManager("[USERNAME-CHANGE] ID_DISTANT_1 BobNewName 192.168.1.2", annuaire);

        assertTrue(annuaire.containsUsername("BobNewName"));
        assertFalse(annuaire.containsUsername("Bob"));
    }

    @Test
    public void testCommandManager_UsernameChangeKeepsID() throws IOException {
        annuaire.addUser(distantUser1);
        UDPManager.commandManager("[USERNAME-CHANGE] ID_DISTANT_1 BobNewName 192.168.1.2", annuaire);

        User updated = annuaire.getUserByID("ID_DISTANT_1");
        assertEquals("BobNewName", updated.getUsername());
        assertEquals("ID_DISTANT_1", updated.getID());
    }

    @Test
    public void testCommandManager_UsernameChangeUpdatesIP() throws IOException {
        annuaire.addUser(distantUser1);
        UDPManager.commandManager("[USERNAME-CHANGE] ID_DISTANT_1 BobNewName 192.168.1.99", annuaire);

        User updated = annuaire.getUserByID("ID_DISTANT_1");
        assertEquals("192.168.1.99", updated.getIP());
    }

    @Test
    public void testCommandManager_QuitRemovesUser() throws IOException {
        annuaire.addUser(distantUser1);
        UDPManager.commandManager("[QUIT] ID_DISTANT_1 Bob 192.168.1.2", annuaire);

        assertFalse(annuaire.containsUsername("Bob"));
    }

    @Test
    public void testCommandManager_QuitNonExistentUser() {
        assertDoesNotThrow(() ->
            UDPManager.commandManager("[QUIT] ID_DISTANT_1 Bob 192.168.1.2", annuaire)
        );
    }

    @Test
    public void testCommandManager_QuitLeavesOthers() throws IOException {
        annuaire.addUser(distantUser1);
        annuaire.addUser(distantUser2);
        annuaire.addUser(distantUser3);

        UDPManager.commandManager("[QUIT] ID_DISTANT_2 Charlie 192.168.1.3", annuaire);

        assertEquals(2, annuaire.getUsers().size());
        assertTrue(annuaire.containsUsername("Bob"));
        assertTrue(annuaire.containsUsername("David"));
        assertFalse(annuaire.containsUsername("Charlie"));
    }

    @Test
    public void testCommandManager_UnknownCommandNoError() {
        assertDoesNotThrow(() ->
            UDPManager.commandManager("[UNKNOWN] ID_DISTANT_1 Bob 192.168.1.2", annuaire)
        );
    }

    @Test
    public void testCommandManager_UnknownCommandNoModification() throws IOException {
        int sizeBefore = annuaire.getUsers().size();
        UDPManager.commandManager("[UNKNOWN] ID_DISTANT_1 Bob 192.168.1.2", annuaire);
        assertEquals(sizeBefore, annuaire.getUsers().size());
    }
}
