package annuaire;


import utils.Settings;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

import observer.AnnuaireObserver;

public class AnnuaireManager {

    private static final AnnuaireManager instance = createInstance();
    private String ID, username, IP;
    private HashMap<String, User> DistantUserMap;
    private final List<AnnuaireObserver> observers = new ArrayList<>();

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                        | */
/* ---------------------------------------------------------------------------------------------- */
/**
 * La classe AnnuaireManager permet de gérer un annuaire local contenant tous les autres utilisateur du réseau OuiChat.
 * De plus cette classe contient plusieurs méthodes permettant d'identifier un utilisateur ou une de spécifiter dans beaucoup de cas possibles
 * Annuaire Manager est un singleton étant donné qu'il existe qu'une seule version de l'annuaire.
 * 
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                                       CONSTRUCTEUR                                          | */
/* ---------------------------------------------------------------------------------------------- */

    public AnnuaireManager() throws IOException {
        
        // Si on est en solomode on prends un ID au hasard car l'adresse mac sera la même (on prends 20 caractères pour avoir 0 chance d'avoir la même)
        if(Settings.soloMode)
        {
            if(Settings.randomID)
            {
                String letters = "abcdefghijklmnopqrstuvwxyz";
                Random random = new Random();

                StringBuilder sb = new StringBuilder(20);
                for (int i = 0; i < 20; i++) {
                    sb.append(letters.charAt(random.nextInt(letters.length())));
                }
                this.ID = sb.toString();
            }else{
                Scanner myObj = new Scanner(System.in);  // Create a Scanner object
                System.out.println("Saisir un ID");

                String id = myObj.nextLine();  // Read user input
                this.ID = id;  // Output user input
            }
        }else{
            // Si il n'y a pas de carte réseau, on suppose que c'est un test.
            if(utils.Utils.getMACString() == null)
            {
                this.ID = "DefaultMacAdress";
            }else{
                this.ID = utils.Utils.getMACString();
            }
        }
        
        this.username = getDefaultUserName();
        this.DistantUserMap = new HashMap<String, User>();
        this.IP = getLocalIP();
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                  GESTION DES INSTANCES                                   | */
/* ---------------------------------------------------------------------------------------------- */

    private static synchronized AnnuaireManager createInstance() {
        try {
            return new AnnuaireManager();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } 
    }

    public static synchronized AnnuaireManager getInstance() {
        return instance;
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                           GESTION / MODIFICATION DE L'ANNUAIRE                              | */
/* ---------------------------------------------------------------------------------------------- */

    public synchronized void addUser(User duser){
        DistantUserMap.put(duser.getID(), duser);
        notifyObservers();    
    }
    public synchronized void setUsername(String username) {
        this.username = username;
        notifyObservers();
    }
    public synchronized void removeUser(User duser) {
        DistantUserMap.remove(duser.getID());
        notifyObservers();
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                     GETTERS USERNAME                                       | */
/* ---------------------------------------------------------------------------------------------- */

    public synchronized String getUsername() {return this.username;}
    public synchronized String getDefaultUserName(){return "user-" + getID();}

/* ---------------------------------------------------------------------------------------------- */
/* |                                        GETTERS ID                                        | */
/* ---------------------------------------------------------------------------------------------- */
    
    public synchronized String getID(){return this.ID;}
    public synchronized String getIDByUsername(String username)
    {
        for (User user : DistantUserMap.values()){
            if(user.getUsername().equals(username))return user.getID();
        }
        return "ERREUR"; 
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                        GETTERS IP                                        | */
/* ---------------------------------------------------------------------------------------------- */

    public synchronized String getUserIP() {return this.IP;}
    public synchronized String getIPByUsername(String username)
    {
        for (User user : DistantUserMap.values()){
            if(user.getUsername().equals(username))return user.getIP();
        }
        return "ERROR";
    }
    public synchronized String getLocalIP() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        while (interfaces.hasMoreElements()) {
            NetworkInterface iface = interfaces.nextElement();

            if (iface.isLoopback() || !iface.isUp()) continue;

            Enumeration<InetAddress> addresses = iface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();

                if (addr instanceof Inet4Address) {
                    return addr.getHostAddress();
                }
            }
        }
        return null;
    }

    /* ---------------------------------------------------------------------------------------------- */
/* |                                       GETTERS USER                                       | */
/* ---------------------------------------------------------------------------------------------- */

    public synchronized User getUserByUsername(String username){return DistantUserMap.get(getIDByUsername(username));}
    
    public synchronized User getUserByID(String ID) {
        if (DistantUserMap.containsKey(ID) == false ) {
            return null;
        }
        return DistantUserMap.get(ID);
    }
   
    public synchronized Map<String, User> getUsers() {return DistantUserMap;}
    
    public User getLocalUser() {return DistantUserMap.get(this.ID);}

/* ---------------------------------------------------------------------------------------------- */
/* |                                     AUTRES MÉTHODES                                        | */
/* ---------------------------------------------------------------------------------------------- */

    public synchronized void printList() {
        System.out.println("Annuaire d'utilisateurs connectés: ");
        for (User user : DistantUserMap.values()){
            System.out.println("-> " + user.getUsername() + " (ID = [" + user.getID() + "] IP = [" + user.getIP() + "] )");
        }
    }
    public synchronized boolean containsUsername(String username)
    {
        for (User user : DistantUserMap.values()){
            if (user.getUsername().equals(username)) {return true;}

        }
        return false;
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                         OBSERVER                                         | */
/* ---------------------------------------------------------------------------------------------- */

    public synchronized void addObserver(AnnuaireObserver o) { observers.add(o); }

    public synchronized void removeObserver(AnnuaireObserver o) { observers.remove(o); }

    private void notifyObservers() {
        for (AnnuaireObserver o : observers) {
            o.onAnnuaireUpdated();
        }
    }

}
