package utils;

import java.util.Arrays;
import java.util.List;

// Juste une classe pour tester le programme sur un seul pc
public final class Settings {

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                       | */
/* ---------------------------------------------------------------------------------------------- */
/**
 * Différents paramètres afin d'éviter les magic numbers
 */

        // Ports
        public static int localReceiverPort = 34000;
        public static int distantReceiverPort = 34001; // Il faut que distantReceiverPort = localReceiverPort + 1; 
        public static int senderPort = 36000;

        public static final boolean soloMode = false; // Le mode solo change le principe de ouichat (usage des ports variant) permettant d'utiliser deux chats sur un même pc. Utilisé pour le débug
        public static final boolean randomID = false; // Quand le mode solo est activé, est ce que l'id est générer aléatoirement?

        public static String broadcastAdress = ""; // If empty, it will automaticaly generate. However, be carreful to have only one ethernet cable and no vm installed

        public static final List<String> banCharacter = Arrays.asList("'", "/", "[", "{", "|", "\"", "}", "]", "\\", "%"); // ban character for username

    }
