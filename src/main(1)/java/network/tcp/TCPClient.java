package network.tcp;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import annuaire.User;
import message.Message;


public class TCPClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private User distantUser;
    
/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                          | */
/* ---------------------------------------------------------------------------------------------- */
/*
*   La classe TCPClient permet d'initier une connection TCP vers un utilisateur distant
*   L'utilisateur est définir par un type DistantUser et une IP donnant un socket utilisé dans le constructeur
*/

/* ---------------------------------------------------------------------------------------------- */
/* |                                      CONSTRUCTEURS                                         | */
/* ---------------------------------------------------------------------------------------------- */

    // Partie client (créer la connection en sachant qui est distant)
    public TCPClient(Socket socket, User distantUser) throws IOException {
        this.socket = socket;
        this.distantUser = distantUser;
        this.in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );
        this.out = new PrintWriter(
            socket.getOutputStream(), true
        );
    }

    // Partie server (accepte sans savoir qui c'est)
    public TCPClient(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );
        this.out = new PrintWriter(
            socket.getOutputStream(), true
        );
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                        CONNECTION                                           | */
/* ---------------------------------------------------------------------------------------------- */

    public static TCPClient getConnectionClient(String ip, User distantUser) throws IOException {

        // Si on se chat à nous même il faut utiliser le localReceiverPort, sinon on va envoyé des paquets sur un port qui n'est pas écouté
        Socket socket = new Socket(ip, utils.Settings.distantReceiverPort);

        return new TCPClient(socket, distantUser);
    }

    public void close() throws IOException {
        socket.close();
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                      SEND & RECEIVE                                        | */
/* ---------------------------------------------------------------------------------------------- */

    public void sendMessage(Message message) {
        out.println(message.toString());
    }

    public Message receiveMessage() throws IOException {
        return (Message.fromString(in.readLine()));
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                    GETTERS & SETTERS                                       | */
/* ---------------------------------------------------------------------------------------------- */

    public User getDistantUser()
    {
        return distantUser;
    }

    public void setDistantUser(String id, String username, String ip)
    {
        distantUser = new User(id, username, ip);
    }
}
