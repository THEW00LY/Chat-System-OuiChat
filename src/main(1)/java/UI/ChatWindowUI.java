package UI;

import javax.swing.*;
import java.awt.*;

public class ChatWindowUI extends JPanel {

    private JPanel messagesPanel;
    private TextFieldStylized inputField;
    private ButtonStylized sendButton;
    private JScrollPane scrollPane;


    public ChatWindowUI() {
        setLayout(new BorderLayout());

        // Panel vertical pour les messages
        messagesPanel = new JPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(Color.decode("#e9e9e9"));
        messagesPanel.add(Box.createVerticalGlue());


        scrollPane = new JScrollPane(messagesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        inputField = new TextFieldStylized(0);
        sendButton = new ButtonStylized("Envoyer");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void addMessage(String text, boolean isLocal) {
        // Wrapper horizontal pour aligner la bulle
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.X_AXIS));
        wrapper.setOpaque(false);

        // Zone texte
        JTextArea textArea = new JTextArea(text);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setFocusable(false);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textArea.setForeground(Color.BLACK);
        textArea.setOpaque(false);
        textArea.setBorder(null);

        // Largeur max ≈ 30 caractères
        int lineHeight = textArea.getFontMetrics(textArea.getFont()).getHeight();
        int MAX_WIDTH = 260;
        int max_height = ((text.length()/30)*lineHeight) +40;
        textArea.setSize(new Dimension(MAX_WIDTH, max_height));
        Dimension pref = textArea.getPreferredSize();
        int width = Math.min(pref.width, MAX_WIDTH);
        int height = Math.max(pref.height, lineHeight); // toujours au moins une ligne
        textArea.setPreferredSize(new Dimension(width, height));

        // Couleur bulle
        Color bubbleColor = isLocal ? Color.decode("#b4eb7c") : Color.decode("#ffffff");

        // Crée la bulle
        ChatBubble bubble = new ChatBubble(textArea, bubbleColor);
        bubble.setMaximumSize(new Dimension(MAX_WIDTH, max_height));
        bubble.setAlignmentY(Component.TOP_ALIGNMENT);

        // Aligne bulle à droite ou gauche
        if (isLocal) {
            wrapper.add(Box.createHorizontalGlue()); // pousse la bulle à droite
            wrapper.add(bubble);
        } else {
            wrapper.add(bubble);
            wrapper.add(Box.createHorizontalGlue()); // pousse le reste à gauche
        }

        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));

        // Ajoute le wrapper au panel des messages
        messagesPanel.add(wrapper);
        messagesPanel.revalidate();
        messagesPanel.repaint();

        // Scroll auto vers le bas
        SwingUtilities.invokeLater(() ->
            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum())
        );
    }


    public JButton getSendButton() {
        return sendButton;
    }

    public JTextField getInputField() {
        return inputField;
    }

}
