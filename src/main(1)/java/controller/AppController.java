package controller;

import java.util.HashSet;
import java.util.Set;

import UI.ChatWindowUI;
import UI.DiscoveryUI;
import UI.MainFrame;
import annuaire.AnnuaireManager;
import annuaire.User;
import network.tcp.TCPClient;
import network.tcp.TCPServer;

public class AppController {

    private final Set<String> knownUsers = new HashSet<>();

    public void start() {
        try {
            // Initialisation du broadcast et du serveur TCP
            utils.Settings.broadcastAdress = utils.Utils.getBroadcastAdress();
            TCPServer.getInstance().startServer();

            DiscoveryUI discoveryUI = new DiscoveryUI();
            MainFrame mainFrame = new MainFrame(discoveryUI);
            mainFrame.setVisible(true);
            // Gestion des mises à jour de la liste d'utilisateurs
        discoveryUI.setOnUsersRefreshed(currentUsers -> {
            Set<String> current = new HashSet<>(currentUsers);

            // Fermer les chats disparus
            for (String oldUser : new HashSet<>(knownUsers)) {
                if (!current.contains(oldUser)) {
                    ChatController controller = ChatControllerRegistry.get(oldUser);
                    if (controller != null) {
                        controller.cleanup();
                    }
                    mainFrame.closeChat(oldUser);
                    ChatControllerRegistry.unregister(oldUser);
                    knownUsers.remove(oldUser);
                }
            }

            // Ouvrir les nouveaux chats
            for (String user : current) {
                if (!knownUsers.contains(user)) {
                    openChatWithUser(user, mainFrame);
                }
            }
        });


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openChatWithUser(String username, MainFrame mainFrame) {
        try {
            AnnuaireManager annuaire = AnnuaireManager.getInstance();
            User target = annuaire.getUserByUsername(username);

            if (ChatControllerRegistry.hasChat(username) || username.equals(annuaire.getUsername())) {
                return; // chat déjà ouvert ou c'est moi
            }

            // Création de la connexion TCP (bloquant mais simple pour test)
            if(target == null)return; // Evite de se connecter à un utilisateur plus présent.
            TCPClient connection = TCPClient.getConnectionClient(target.getIP(), target);

            // Création de l'UI
            ChatWindowUI chatPanel = new ChatWindowUI();
            mainFrame.openChat(username, chatPanel);

            // Création du controller et enregistrement
            ChatController controller = new ChatController(chatPanel, connection);
            ChatControllerRegistry.register(username, controller);

            // Ajout à knownUsers
            knownUsers.add(username);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
