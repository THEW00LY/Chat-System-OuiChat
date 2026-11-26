package database;

import java.io.File;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import annuaire.AnnuaireManager;
import annuaire.User;
import java.util.ArrayList;

import utils.Colors;
import message.Message;

public class Database {

    private static final String messages_history_url = "src/main/java/database/messages_history.db";
    private static final String history_table = "MESSAGE_HISTORY";
    private static final String db_url = "jdbc:sqlite:" + messages_history_url;

    public static void databaseInit() {
        File f = new File(messages_history_url);
        if (!f.exists()) {
            System.out.println(Colors.GRAY + "La base de données n'existe pas encore.\n Création en cours..." + Colors.RESET);
            databaseCreator();
        }
        System.out.println(Colors.GREEN + "Connection à la base de donnée réussit !" + Colors.RESET);
    }

    public static void removeDB() {
        File f = new File(messages_history_url);
        if (f.exists()) {
            f.delete();
        }
    }

    public static void databaseCreator() {
        try (var conn = DriverManager.getConnection(db_url)) {
            if (conn == null)
                return;
            Statement stmt = conn.createStatement();
            // Creation de la table message_history
            String sql = "CREATE TABLE " + history_table +
                    " (sender_id VARCHAR(255)," +
                    " receiver_id VARCHAR(255)," +
                    " date BIGINT," +
                    " message VARCHAR(300))";
            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            System.err.println(Colors.RED + "Erreur lors de la création de la db" + Colors.RESET);
            e.printStackTrace();
        }
    }

    public static void insertMessage(Message message) {
        try (var conn = DriverManager.getConnection(db_url)) {

            String sql = "INSERT INTO " + history_table + " (sender_id, receiver_id, date, message) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, message.getSender().getID());
            ps.setString(2, message.getReceiver().getID());
            ps.setLong(3, message.getDate());
            ps.setString(4, message.getText());

            ps.executeUpdate();
            ps.close();

        } catch (SQLException e) {
            System.err.println(Colors.RED + "Une erreur est survenu lors de l'enregistrement dans la base de données. Le message n'a pas pu être sauvegardé !" + Colors.RESET);
            e.printStackTrace();
        }
    }

    public static void deleteMessage(Message message) {
    try (var conn = DriverManager.getConnection(db_url)) {

        String sql = "DELETE FROM " + history_table + " WHERE sender_id = ? AND receiver_id = ? AND date = ? AND message = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, message.getSender().getID());
        ps.setString(2, message.getReceiver().getID());
        ps.setLong(3, message.getDate());
        ps.setString(4, message.getText());

        ps.executeUpdate();
        ps.close();

    } catch (SQLException e) {
        System.err.println(Colors.RED + "Une erreur est survenue lors de la suppression du message dans la base de données !" + Colors.RESET);
        e.printStackTrace();
    }
}


    // distantUser = null, si on veut récupérer tous les messages.
    public static ArrayList<Message> getAllMessageWithUser(User distantUser)
    {
        ArrayList<Message> listMessages= new ArrayList<Message>();
        AnnuaireManager annuaire = AnnuaireManager.getInstance();
        try (var conn = DriverManager.getConnection(db_url)) {
            if (conn == null) return listMessages;
            Statement stmt = conn.createStatement();
            // Creation de la table message_history
            String sql = "SELECT * FROM " + history_table;
            ResultSet res = stmt.executeQuery(sql);

            while (res.next()) {
                // Récupérer par nom de colonne

                String sender_id = res.getString("sender_id");
                String receiver_id = res.getString("receiver_id");


                // On regarde si on doit récupérer le message
                if(distantUser == null || sender_id.equals(distantUser.getID()) || receiver_id.equals(distantUser.getID()))
                {
                    long date = res.getLong("date");
                    String message = res.getString("message");

                    // Afficher les valeurs
                    User sender = annuaire.getUserByID(sender_id);
                    User receiver = annuaire.getUserByID(receiver_id);

                    Message m = new Message(sender, receiver, message, date);
                    listMessages.add(m);
                }


            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de la db");
            e.printStackTrace();
        }
        return listMessages;
    }

    public static void printAllMessages() {
        ArrayList<Message> messageList = getAllMessageWithUser(null);
        for(Message message : messageList)
        {
            message.showMessage();
        }
    }
}