package UI;

import annuaire.AnnuaireManager;
import annuaire.User;
import network.Discovery;
import network.udp.UDPManager;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.function.Consumer;
import java.util.function.Supplier;

import observer.AnnuaireObserver;

public class DiscoveryUI extends JPanel implements AnnuaireObserver {

    private DefaultListModel<String> listModel;
    private JListStylized<String> userList;
    private TextFieldStylized usernameField;
    private ButtonStylized setUsernameButton;
    private ButtonStylized quitButton;
    private AnnuaireManager annuaire;
    private Discovery discovery;
    
    private Runnable onListClearedCallback;
    private Supplier<String> onBeforeRefreshCallback;

    private Consumer<java.util.List<String>> onUsersRefreshed;
    private Consumer<String> onAfterRefreshCallback;

    public static DiscoveryUI discoveryUI;

    public DiscoveryUI() throws IOException {
        annuaire = AnnuaireManager.getInstance();
        discovery = new Discovery();
        DiscoveryUI.discoveryUI = this; // Permet d'accéder depuis d'autre class (-> Appeller showErrorMessage)
        startDiscovery(); // Lance UDP/TCP
        AnnuaireManager.getInstance().addObserver(this);

        setLayout(new BorderLayout());
        initUI();
        askUsernamePopup();
        
        quitButton.addActionListener(e -> {
            try {
                discovery.Disconnect();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            System.exit(0);
        });
    }

    @Override
    public void onAnnuaireUpdated() {
        SwingUtilities.invokeLater(this::refreshUsers);
    }

    public void dispose() {
        AnnuaireManager.getInstance().removeObserver(this);
    }

    private void initUI() {
        listModel = new DefaultListModel<>();
        userList = new JListStylized<>(listModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        usernameField = new TextFieldStylized(10);
        setUsernameButton = new ButtonStylized("Changer username");
        setUsernameButton.addActionListener(e -> {
            try {
                setUsername();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        });

        quitButton = new ButtonStylized("Déconnection");
        
        //
        JPanel topPanel = new JPanel();
        JLabel usernameText = new JLabel("Nom d'utilisateur :");
        usernameText.setForeground(Color.WHITE);
        topPanel.add(usernameText);
        topPanel.add(usernameField);
        topPanel.add(setUsernameButton);
        topPanel.setBackground(Color.decode("#1d1d1d"));

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(quitButton);

        add(topPanel, BorderLayout.NORTH);
        JScrollPane annuaireList = new JScrollPane(userList);
        annuaireList.setBorder(null);
        add(annuaireList, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        bottomPanel.setBackground(Color.decode("#1d1d1d"));
    }
    
    //fenetre d'entrée un peu stylisée
    private void askUsernamePopup() throws IOException {
        String defaultUsername = annuaire.getDefaultUserName();

        // Champ texte stylisé
        TextFieldStylized inputField = new TextFieldStylized(15);
        inputField.setText(defaultUsername);

        // Label stylisé
        JLabel titleLabel = new JLabel("OuiChat");
        titleLabel.setForeground(Color.decode("#b4eb7c"));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Panel principal
        JPanel panel = new JPanel(new BorderLayout(0, 1));
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(inputField, BorderLayout.CENTER);

        // Crée le dialog
        final JDialog dialog = new JDialog((Frame) null, "Choisissez votre nom d'utilisateur", true);
        dialog.setContentPane(panel);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(this);

        // Boutons stylisés
        ButtonStylized okButton = new ButtonStylized("Valider");

        // Panel pour les boutons
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(okButton);
        panel.add(buttonsPanel, BorderLayout.SOUTH);

        // Action pour OK
        okButton.addActionListener(e -> dialog.dispose());
        inputField.addActionListener(e -> dialog.dispose());

        // Affiche le dialog
        dialog.setVisible(true);

        // Récupère la valeur
        String username = inputField.getText().trim();
        if (username.isEmpty()) {
            username = defaultUsername;
        }
        usernameField.setText(username.trim());
        UDPManager.rename(username);
    }



    private void setUsername() throws IOException {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nom d'utilisateur vide !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        UDPManager.rename(username);
    }

    private void startDiscovery() {
        try {
            discovery.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void refreshUsers() {
        String previouslySelectedUser = null;
        if (onBeforeRefreshCallback != null) {
            previouslySelectedUser = onBeforeRefreshCallback.get();
        }

        listModel.clear();
        for (User user : annuaire.getUsers().values()) {
            if (user.getUsername().equals(annuaire.getUsername()) ) {
                listModel.addElement(user.getUsername());
                continue;
            }
            listModel.addElement(user.getUsername());
        }

        if (onUsersRefreshed != null) {
            java.util.List<String> users = java.util.Collections.list(listModel.elements());
            onUsersRefreshed.accept(users);
        }

        if (listModel.isEmpty() && onListClearedCallback != null) {
            onListClearedCallback.run();
        }

        if (onAfterRefreshCallback != null) {
        onAfterRefreshCallback.accept(previouslySelectedUser);
    }
    }

    public void setOnListClearedCallback(Runnable callback) {
        this.onListClearedCallback = callback;
    }

    public void setOnUsersRefreshed(Consumer<java.util.List<String>> callback) {
        this.onUsersRefreshed = callback;
    }

    public void setOnBeforeRefreshCallback(Supplier<String> callback) {
        this.onBeforeRefreshCallback = callback;
    }

    public void setOnAfterRefreshCallback(Consumer<String> callback) {
        this.onAfterRefreshCallback = callback;
    }

}
