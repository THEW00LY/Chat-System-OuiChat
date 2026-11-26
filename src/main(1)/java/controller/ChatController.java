package controller;

import java.util.ArrayList;

import javax.swing.SwingUtilities;
import UI.ChatWindowUI;
import annuaire.AnnuaireManager;
import annuaire.User;
import database.Database;
import message.Message;
import network.tcp.TCPClient;
import network.tcp.TCPServer;
import observer.MessageListener;
import utils.Settings;

public class ChatController implements MessageListener {

    private final ChatWindowUI window;
    private final TCPClient connection;

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                         | */
/* ---------------------------------------------------------------------------------------------- */

/*
 *  La classe chat controller permet la manipulation du tcaht dans son ensemble (Réception, Emission)
 * C'est cette classe qui fait également le lien avec la DB
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                                       CONSTRUCTEUR                                         | */
/* ---------------------------------------------------------------------------------------------- */

    public ChatController(ChatWindowUI window, TCPClient connection) {
        this.window = window;
        this.connection = connection;
        restoreHistoric();
        // Envoi via UI
        window.getSendButton().addActionListener(e -> send()); // Bouton
        window.getInputField().addActionListener(e -> send()); // Touche entrée

        TCPServer.getInstance().addObserver(this);
    }

    public void cleanup() {
        TCPServer.getInstance().removeObserver(this);
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                         ÉMISSION                                           | */
/* ---------------------------------------------------------------------------------------------- */

    public void send() {
        String text = window.getInputField().getText().trim();
        if (text.isEmpty()) return;

        User distantUser = connection.getDistantUser();
        User localUser = AnnuaireManager.getInstance().getLocalUser();
        Message message = new Message(localUser, distantUser, text);
        Database.insertMessage(message);
        connection.sendMessage(message);
        window.addMessage(message.toStringBeautiful(), true);
        window.getInputField().setText("");
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                        RÉCEPTION                                            | */
/* ---------------------------------------------------------------------------------------------- */
// On utilise un observer permettant de faire le lien avec l'UI
    @Override
    public void onMessage(Message msg) {
        if(!Settings.soloMode)Database.insertMessage(msg);
        SwingUtilities.invokeLater(() ->
            window.addMessage(
                msg.toStringBeautiful(),
                false
            )
        );
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                               RÉCUPÉRATION DE L'HISTORIQUE                                 | */
/* ---------------------------------------------------------------------------------------------- */    

    public void restoreHistoric()
    {
        User distantUser = connection.getDistantUser();
        ArrayList<Message> listMessageHistoy = Database.getAllMessageWithUser(distantUser);
        boolean isLocal;

        for(Message message : listMessageHistoy)
        {
            // isLocal : True -> Envoie de message / False -> reception de message.
            if(message.getSender() == null)continue;
                
            isLocal = (!message.getSender().getID().equals(distantUser.getID()));
            window.addMessage(message.toStringBeautiful(), isLocal);

        }
    }

}
