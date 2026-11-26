import javax.swing.SwingUtilities;

import database.Database;
import utils.Settings;
import utils.Utils;
import controller.*;

public class Main {
    public static void main(String[] args) {
        
        Utils.setConnected(true);
        Database.databaseInit();
        
        if (!Settings.soloMode) {
            Settings.localReceiverPort = 34000;
            Settings.distantReceiverPort = 34000;
        }

        SwingUtilities.invokeLater(() -> {
            new AppController().start();
        });
    }
}
