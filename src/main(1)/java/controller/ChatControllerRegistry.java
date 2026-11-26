package controller;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry global des ChatController
 * 1 utilisateur = 1 chat = 1 connexion TCP
 */
public class ChatControllerRegistry {

    // username -> controller
    private static final Map<String, ChatController> controllers =
            new ConcurrentHashMap<>();

    private ChatControllerRegistry() {
        // utilitaire statique
    }

    /* =========================
       REGISTRATION
       ========================= */

    public static void register(String username, ChatController controller) {
        controllers.put(username, controller);
    }

    public static void unregister(String username) {
        controllers.remove(username);
    }

    /* =========================
       QUERIES
       ========================= */

    public static boolean hasChat(String username) {
        return controllers.containsKey(username);
    }

    public static ChatController get(String username) {
        return controllers.get(username);
    }

    /* =========================
       CLEANUP / BULK OPS
       ========================= */

    public static void clearAll() {
        controllers.clear();
    }

    public static void removeUsersNotIn(java.util.Set<String> activeUsers) {
        controllers.keySet().removeIf(username ->
                !activeUsers.contains(username)
        );
    }

    /* =========================
       DEBUG
       ========================= */

    public static int size() {
        return controllers.size();
    }
}
