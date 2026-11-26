package network.tcp;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import observer.MessageListener;
import message.Message;
import utils.Colors;
import utils.Settings;

public class TCPServer{

    private static final TCPServer instance = createInstance();
    private ServerSocket serverSocket;
    private final List<MessageListener> observers = new ArrayList<>();

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                         | */
/* ---------------------------------------------------------------------------------------------- */

/**
 * Le but de cette TCPServer est de pouvoir recevoir des message de différents tchat.
 * TCP Server est un singleton, il est donc unique pour tout le programme
 * TCP Server recoit TOUTES les conversations des autres users, cependant il va différencier chaque user grâce à leurs ID
 * Afin de communiquer avec la UI, on utilise des observer. Ceux ci permettent de notifier l'interface d'un changement (càd réception de message)
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                                   INSTANCE / SINGLETON                                     | */
/* ---------------------------------------------------------------------------------------------- */

    private static synchronized TCPServer createInstance() {
        return new TCPServer(); 
    }
    
    //récup d'instance
    public static synchronized TCPServer getInstance() {
        return instance;
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                   LANCEMENT DU SERVEUR                                      | */
/* ---------------------------------------------------------------------------------------------- */

    public void startServer() throws IOException {

        // Partie 1 : Création du serveur d'écoute

        new Thread(() -> {
            // Tentative avec les paramètres par défaut
            try{ 
                serverSocket = new ServerSocket(utils.Settings.localReceiverPort);
            //Echec, tentative avec les paramètres soloMode (si activé)
            }catch (IOException e) {
                if(utils.Settings.soloMode)
                {
                    // Swap two variables
                    Settings.localReceiverPort += Settings.distantReceiverPort;
                    Settings.distantReceiverPort = Settings.localReceiverPort - Settings.distantReceiverPort;
                    Settings.localReceiverPort -= Settings.distantReceiverPort;
                
                    try {
                        serverSocket = new ServerSocket(utils.Settings.localReceiverPort);

                    } catch (IOException e1) {
                        System.err.println(Colors.RED + "Echec de la création de la communication TCP.");
                        e1.printStackTrace();
                    }
                }
            }
                
            // Partie 2 : Le serveur est créer, on attends désormais les demande de cahts

                while (true) {
                    Socket clientSocket;
                    try {
                        clientSocket = serverSocket.accept();
                        TCPClient connection = new TCPClient(clientSocket);
                        System.out.println(Colors.GREEN + "Client connecté." + Colors.RESET);

                        new Thread(() -> receptionMessage(connection)).start();

                    } catch (IOException e) {
                        System.err.println(Colors.RED + "Une demande de connection à eu lieu, mais la création du socket à échoué !");
                        e.printStackTrace();
                    }

                }
            }).start();
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                  RECEPTION DES MESSAGES                                     | */
/* ---------------------------------------------------------------------------------------------- */

    private void receptionMessage(TCPClient connection) {

        try {
            Message msg;
            while ((msg = connection.receiveMessage()) != null) 
            {
                notifyObservers(msg);
            }
            System.out.println(Colors.GREEN + "Client déconnecté." + Colors.RESET);

        } catch (IOException e) {
            System.out.println(Colors.GREEN + "Client déconnecté." + Colors.RESET);
        }
    }


/* ---------------------------------------------------------------------------------------------- */
/* |                                         OBSERVER                                            | */
/* ---------------------------------------------------------------------------------------------- */

    public void addObserver(MessageListener m )
    {
        observers.add(m);
    }

    public void removeObserver(MessageListener m)
    {
        observers.remove(m);
    }

    private void notifyObservers(Message msg) {
        for (MessageListener o : observers) {
            o.onMessage(msg);
        }
    }
}
