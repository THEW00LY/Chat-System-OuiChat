package network;
import java.io.IOException;

import annuaire.AnnuaireManager;
import network.udp.UDPManager;
import network.udp.UDPSender;

public class Discovery {

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                       | */
/* ---------------------------------------------------------------------------------------------- */

/*
 *  La classe Discovery permet simplement de lancer le processus de découverte des utilisateur sur le réseau local 
 * 
 */

    public void start() throws IOException {
        AnnuaireManager manager = AnnuaireManager.getInstance();

        // Lancer le thread UDP
        UDPManager networkThread = new UDPManager();
        networkThread.start();

        // Envoyer JOIN
        UDPSender.broadcast("[JOIN]", manager);
    }

    public void Disconnect() throws IOException{
        AnnuaireManager manager = AnnuaireManager.getInstance();
        UDPSender.broadcast("[QUIT]", manager);
    }

}


