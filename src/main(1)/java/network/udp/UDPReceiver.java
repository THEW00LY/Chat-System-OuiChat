package network.udp;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

import annuaire.AnnuaireManager;

import utils.*;


public class UDPReceiver {

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                          | */
/* ---------------------------------------------------------------------------------------------- */

/*
 * La classe UDPReceiver permet la gestion des requêtes entrantes d'autres utilisateurs.
 * [JOIN] : Un autre utilisateur vient de se connecter. Il faut alors répondre avec JOIN-RESPOND afin de le signaler notre annuaire
 * [JOIN-RESPOND] : Un utilisateur à répondu à notre JOIN. Il faut alors mettre à jour l'annuaire
 * [USERNAME-CHANGE] : Un utilistaeur distant a mis à jour son pseudonyme
 * [QUIT] : Un utilisateur distant vient de quitter l'application
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                                        RÉCEPTION                                            | */
/* ---------------------------------------------------------------------------------------------- */

    public static void receiveBroadcastUDP() throws IOException
    {
        final int bufsize = 2048;
        DatagramSocket socket = new DatagramSocket(Settings.localReceiverPort);

        while (Utils.isConnected()) {

            byte[] buf = new byte[bufsize];
            String received = "null";
            DatagramPacket inPacket = new DatagramPacket(buf, buf.length);

            socket.receive(inPacket); // <-- Bloquant la deuxième fois

            received = new String(inPacket.getData(), 0, inPacket.getLength());

            //A command has been received, It transmited to commandMangaer
            UDPManager.commandManager(received, AnnuaireManager.getInstance()); 
        }
        socket.close();
    }
}
