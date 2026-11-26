package annuaire;

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                       | */
/* ---------------------------------------------------------------------------------------------- */
/*
 * La classe User permet d'identifier un utilisateur de OuiChat en utilisant son ID, son username et son IP. 
 */

public class User {
    String ID;
    String Username;
    String IP;
    
    public User(String ID, String Username, String IP){
        this.ID=ID;
        this.Username=Username;
        this.IP = IP;
    }

    public String getID(){
        return this.ID;
    }

    public String getUsername(){
        return this.Username;
    }

    public String getIP() {
        return this.IP;
    }
}

