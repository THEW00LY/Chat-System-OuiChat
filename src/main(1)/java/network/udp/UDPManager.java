package network.udp;

import java.io.IOException;

import javax.swing.JOptionPane;

import UI.DiscoveryUI;
import annuaire.AnnuaireManager;
import annuaire.User;
import utils.Colors;
import utils.Settings;

public class UDPManager extends Thread{


/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                          | */
/* ---------------------------------------------------------------------------------------------- */

/**
 * Le principe de UDP Manager est de gérer l'ensemble des requêtes UDP
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                           CRÉATION DES THREADS RÉCEPTION UDP                               | */
/* ---------------------------------------------------------------------------------------------- */
// Lors de la création du thread, si la création du thread et que le "mode solo" est activé, alors la méthode ré-essaye avec un autre port.
    @Override 
    public void run(){
        try {
             UDPReceiver.receiveBroadcastUDP(); 
        } catch (IOException e) {
            if(Settings.soloMode)
            {
                Settings.localReceiverPort++;
                Settings.distantReceiverPort--;
                try {
                    UDPReceiver.receiveBroadcastUDP();
                } catch (IOException e1) {
                    System.out.println(Colors.RED + "Problème lors de la création du thread réception UDP" + Colors.RESET);
                    e1.printStackTrace();
                }
            }
            else
            {
                System.out.println(Colors.RED + "Le thread a planté. Si vous utilisez plusieurs instances de OuiChat sur un seul PC. Avez-vous activé SoloMode (limité à deux instances) ?" + Colors.RESET);
            }
            e.printStackTrace();
        }
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                               GESTION DES MESSAGES ENVOYÉS                                 | */
/* ---------------------------------------------------------------------------------------------- */

    public static void rename(String username) throws IOException {
        AnnuaireManager manager = AnnuaireManager.getInstance();
        if(manager.containsUsername(username) && (!manager.getUsername().equals(username)))
        {
            JOptionPane.showMessageDialog(DiscoveryUI.discoveryUI, username + " est déjà pris. Veuillez saisir un autre nom d'utilisateur", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (String banC : utils.Settings.banCharacter)
        {
            if(username.contains(banC))
            {
                JOptionPane.showMessageDialog(DiscoveryUI.discoveryUI, banC + " est un caractère interdit. Veuillez saisir un autre nom d'utilisateur", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        manager.setUsername(username);
        UDPSender.broadcast("[USERNAME-CHANGE]", manager);
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                GESTION DES MESSAGES REÇUS                                  | */
/* ---------------------------------------------------------------------------------------------- */

    // La méthode "commandManager" recoit en paramètre une chaine de caractère de la forme "[COMMAND] ID_Distant Username_Distant IP_Distant". Distant représente l'utilisateur distant qui a envoyé le message.
    public static void commandManager(String str, AnnuaireManager annuaire) throws IOException
    {

        String[] splitStr = str.split("\\s+");
        String command = splitStr[0];
        String Distant_ID = splitStr[1];
        String Distant_Username = splitStr[2];
        String Distant_IP = splitStr[3];

        User duser = new User(Distant_ID, Distant_Username, Distant_IP);
        switch (command)
        {
            case "[JOIN]":
                System.out.println(Colors.GRAY + "[THREAD] Connexion de : " + Distant_Username + " (id = " + Distant_ID + ")" + Colors.RESET);
                annuaire.addUser(duser);
                UDPSender.broadcast("[JOIN-RESPOND]", annuaire);
                break;
            
            case "[JOIN-RESPOND]":
                if(annuaire.getUserByID(duser.getID()) == null) {
                    annuaire.addUser(duser);
                    System.out.println(Colors.GRAY + "[THREAD] Utilisateur déjà présent détecté : " + duser.getUsername() + "(id = " + duser.getID() + ")" + Colors.RESET);
                }  // On sait pas encore unicast ^^  
                break;

            case "[USERNAME-CHANGE]":
                System.out.println(Colors.GRAY + "[THREAD] Mise à jour du pseudonyme : (" + annuaire.getUserByID(Distant_ID).getUsername() + " -> " + Distant_Username + ") - (id = " + Distant_ID + ")" + Colors.RESET);
                annuaire.removeUser(duser);
                annuaire.addUser(duser);
                break;
            
            case "[QUIT]":
                System.out.println(Colors.GRAY + "[THREAD] Deconnexion de : " + Distant_Username + "(id = " + Distant_ID + ")" + Colors.RESET);
                annuaire.removeUser(duser);
                break;

            default:
                System.out.println(Colors.RED + "[ERROR] Commande inconnu. Contacter un administrateur" + Colors.RESET);
                break;

        }
    }
    
}

