package utils;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;

public class Utils {
    
    private static boolean isConnected;

/* ---------------------------------------------------------------------------------------------- */
/* |                                       INFORMATIONS                                       | */
/* ---------------------------------------------------------------------------------------------- */

/*
 * La classe Utils contiennt de nombreuses méthodes divers utiles pour ouiChat 
 */

/* ---------------------------------------------------------------------------------------------- */
/* |                                          RÉSEAU                                          | */
/* ---------------------------------------------------------------------------------------------- */

    // L'adresse de broadcast diffère (par exemple 255.255.255.255 ne fonctionne pas sur macOS)
    // On va donc la récupérer automatiquement. Cependant si il y a plusieurs adresses ip sur une machine cela peut induire en erreur !
    public static String getBroadcastAdress()
    {
        if(!utils.Settings.broadcastAdress.equals(""))return utils.Settings.broadcastAdress;

        ArrayList<String> broadcastAdress = new ArrayList<String>();
        try {
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            // Ignore les interfaces inactives ou loopback
            if (!ni.isUp() || ni.isLoopback())
                continue;

            for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                InetAddress broadcast = ia.getBroadcast();
                if (broadcast != null) {
                    broadcastAdress.add(broadcast.getHostAddress());
                }
            }
        }
        } catch (SocketException e) {
        System.err.println("Error during obtention of broadcast address");
        e.printStackTrace();
        }
    
        if(broadcastAdress.size() > 1)
        {
            System.out.println(Colors.YELLOW + "[WARNING] : There are many broadcast. Have you many ethernet cable or VM enabled. The first one was selected : " + Colors.UNDERLINE + broadcastAdress.get(0) + Colors.RESET);
            System.out.println(Colors.YELLOW + "To force a specific broadcast adress, please insert it in utils.Settings.java" + Colors.RESET);
        }

    return broadcastAdress.get(0);
    }

    // L'adresse mac d'un ordinateur macOS est différente, on donc séparer l'attribution Linux/Windows de macOS
    public static String getMACString() throws IOException
    {
        final StringBuilder sb = new StringBuilder();

        String SE = System.getProperty("os.name").toLowerCase();
        if(SE.indexOf("mac") >= 0)
        {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();

                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp())
                    continue;

                byte[] mac = ni.getHardwareAddress();
                if (mac != null) {
                    for (byte b : mac) {
                        sb.append(String.format("%02X:", b));
                    }
                    sb.deleteCharAt(sb.length() - 1);
                    break;
                }
            }

        }
        else
        {
            final NetworkInterface netInf = NetworkInterface.getNetworkInterfaces().nextElement();
            final byte[] mac = netInf.getHardwareAddress();
            if(mac == null)return "DefaultMAC"; // On suppose que si il n'y a pas d'adresse mac, donc aps de carte réseau c'est les tests.
            for (int i = 0; i < mac.length; i++) {
                sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));        
            }
        }
        return sb.toString();
    }

/* ---------------------------------------------------------------------------------------------- */
/* |              GESTION DE LA CONNECTION (UTILE POUR LA RÉCEPTION DE MESSAGES)              | */
/* ---------------------------------------------------------------------------------------------- */

    public static boolean isConnected()
    {
        return isConnected;
    }

    public static void setConnected(boolean connect)
    {
        isConnected = connect;
    }

/* ---------------------------------------------------------------------------------------------- */
/* |                                          DIVERS                                          | */
/* ---------------------------------------------------------------------------------------------- */

    public static void help()
    {
        System.out.print(Colors.GRAY);
        System.out.println("--------------------------");
        System.out.println("There is command list (you need to type % but {} :");
        System.out.println("");
        System.out.println("%help% -> Get commands list");
        System.out.println("%rename% {username} -> Change Username");
        System.out.println("%getusers% -> list connected users");
        System.out.println("%quit% -> Quit ouichat");
        System.out.println("--------------------------" + Colors.RESET);
    }

    public static void printLogo()
    {
        // Toutes ressemblance avec un logo déjà existant n'est pas fortuite
        String art = """
            =====================================================================================================================================================
            ==========================+:         :+==============================================================================================================
            ======================                    :==========================================================================================================
            ===================                          -=======================================================================================================
            =================                              .=====================================================================================================
            ===============-                                 ====================================================================================================
            ==============                                    +==================================================================================================
            =============-           .              :          +=================================================================================================
            =============          ====+          +====         =================================================================================================
            ============.          +===           .====         +================================================================================================
            ============                                   +=====================================================================================================
            ============                              -====.          ===========================================================================================
            ============-                           ===                   :=============   ===.  ====  .==========        ==   ==================   =============
            =============                         ===                        ============  -==    ==   ==+   -==+   ====   =   +++=======  .+==::   .:===========
            ==============                      +==                            ==========   =:    ==   +   .    +  =========        .=   :+   +       ===========
            ==============+                    ==-                              ==========  +  +   :  =         =  =========   ===   ==+:      ==   =============
            ================                  ==+      +===         ===.         =========     ==     =   ++++++=  -====   +   ===:  =   :++   ==   =============
            =================+                ==       :===         ===           ========-   ===    ==+   -    =         .=   ===:  =   +=+   ==    .===========
            ====================             .=+                                  =========+ +====: +====+   :=====+   .+===   ===:  +=.       ====   ===========
            =====================            -==                                  ===============================================================================
            ====================.    ======+=-==                                  ===============================================================================
            ====================  ==============                                 -===============================================================================
            =====================================                                ================================================================================
            ======================================                              =================================================================================
            =======================================-                          ===================================================================================
            =========================================-                      +====================================================================================
            ============================================.                   =====================================================================================
            ==================================================-...-+======. =====================================================================================
            =====================================================================================================================================================

             """;
        System.out.println(Colors.GREEN + art + Colors.RESET);
        
    }
}
