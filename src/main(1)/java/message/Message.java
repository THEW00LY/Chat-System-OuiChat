package message;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

import annuaire.AnnuaireManager;
import annuaire.User;
import utils.*;



public class Message {
    private User sender;
    private User receiver;
    private long date; // Format System.currentTimeMillis();
    private String text;

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                       | */
/* ---------------------------------------------------------------------------------------------- */
/*
 * Dans tout OuiChat, la gestion des messages se fait par un objet Message composé de : 
 * - User distant
 * - User receveur
 * - Date (d'envoie)
 * - Message (text)
 * 
 * Cependant pour transmettre un message, il faut une chaine de caractère étant donné que les protocoles de Java ne prennent pas encore en compte
 * la transmission du type Message (nous sommes en train de déposer les brevets).
 * */

/* ---------------------------------------------------------------------------------------------- */
/* |                                      CONSTRUCTEURS                                         | */
/* ---------------------------------------------------------------------------------------------- */

    public Message (User sender, User receiver, String text) {
        this.sender = sender;
        this.receiver = receiver;
        this.date = System.currentTimeMillis();
        this.text = text;
    }

    public Message (User sender, User receiver, String text, long date) {
        this.sender = sender;
        this.receiver = receiver;
        this.date = date;
        this.text = text;
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                          CONVERSION MESSAGE <-> STRING + PRINT                              | */
/* ---------------------------------------------------------------------------------------------- */

// Utiliser pour envoyer le message (format non lisible)
    @Override
    public String toString()
    {
        return  this.sender.getID() + "|" + 
                this.sender.getUsername() + "|" +
                this.sender.getIP() + "|" +
                this.receiver.getID() + "|" + 
                this.receiver.getUsername() + "|" + 
                this.receiver.getIP() + "|" + 
                Long.toString(this.date) + "|" + 
                this.text;
    }

    public static Message fromString(String msg)
    {
        String[] splitStr = msg.split("\\|", 8); // La limite est utile car le message pourrait contenir des |
        String senderID = splitStr[0];
        String senderUsername = splitStr[1];
        String senderIP = splitStr[2];

        String receiverID = splitStr[3];
        String receiverUsername = splitStr[4];
        String receiverIP = splitStr[5];

        String date = splitStr[6];

        String text = splitStr[7];

        User sender = new User(senderID, senderUsername, senderIP);
        User receiver = new User(receiverID, receiverUsername, receiverIP);

        Message mes = new Message(sender, receiver, text, Long.parseLong(date));
        return mes;
    }

    // Utilisé pour convertir le message en format visible pour le terminal
    public void showMessage()
    {
        Date d = new Date(this.date);
        System.out.println(Colors.CYAN + Colors.BOLD + "(" + d + ") " + this.sender.getUsername() + " -> " + this.receiver.getUsername() + " : " + Colors.RESET + Colors.CYAN + this.text + Colors.RESET);
    }

    // Utilisé pour convertir le message en format visible pour l'UI
    public String toStringBeautiful()
    {
        Instant instant = Instant.ofEpochMilli(this.date);
        LocalDateTime time = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();

        return (time.getDayOfMonth() + "/" + time.getMonthValue() + " " + time.getHour() + ":" + time.getMinute() + " -> "  + this.text);
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                    GETTERS ET SETTERS                                    | */
/* ---------------------------------------------------------------------------------------------- */

    public User getSender() {
        return this.sender;
    }

    public User getReceiver() {
        return this.receiver;
    }   

    public long getDate() {
        return this.date;
    }

    public String getText() {
        return this.text;
    }

    public boolean equals(Message other) {
        if(other.getSender() == null || this.getSender() == null) return false;
        return this.sender.getID().equals(other.sender.getID()) &&
               this.receiver.getID().equals(other.receiver.getID()) &&
               this.date == other.date &&
               this.text.equals(other.text);
    }
}
