package network.udp;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import annuaire.AnnuaireManager;
import utils.Settings;



public class UDPSender {

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                         | */
/* ---------------------------------------------------------------------------------------------- */

/**
 * La classe UDPSender permet d'envoyer des messages en UDP.
 * Seulement des broadcast peuvent être envoyer dans le cadre de notre projet.
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                                    ENVOIE DE MESSAGE                                       | */
/* ---------------------------------------------------------------------------------------------- */

    public static int broadcast(String command, AnnuaireManager annuaire) throws IOException
    {   

        String message = command + " " + annuaire.getID() + " " + annuaire.getUsername() + " " + annuaire.getUserIP();
        final int bufsize = 2048;
        DatagramSocket socket = new DatagramSocket();

        InetAddress senderAddress = InetAddress.getByName(utils.Settings.broadcastAdress);
        byte[] buf = new byte[bufsize];
        if(message.length() > bufsize) 
        { 
            socket.close();
            return -1;
        }
        buf = message.getBytes();
        DatagramPacket outPacket = new DatagramPacket(buf, buf.length, senderAddress, Settings.distantReceiverPort);
        socket.send(outPacket);
        if(Settings.soloMode)
        {
            DatagramPacket selfPacket = new DatagramPacket(buf, buf.length, senderAddress, Settings.localReceiverPort);
            socket.send(selfPacket);
        }
        socket.close();
        return 0;
    }
}
