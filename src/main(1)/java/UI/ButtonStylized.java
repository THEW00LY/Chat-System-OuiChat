package UI;

import javax.swing.*;
import java.awt.*;

public class ButtonStylized extends JButton {

    private static final int ARC = 16;

    private final Color bgNormal = Color.decode("#7fdb82");
    private final Color bgHover  = Color.decode("#a2ffa6");
    private final Color bgPressed = Color.WHITE;

    private final Color textNormal = Color.WHITE;
    private final Color textPressed = Color.decode("#4CAF50");

    public ButtonStylized(String label) {
        super(label);

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);

        setForeground(textNormal);
        setFont(new Font("SansSerif", Font.BOLD, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        ButtonModel model = getModel();

        // Choix des couleurs selon l'état
        if (!model.isEnabled()) {
            g2.setColor(Color.GRAY);
        } else if (model.isPressed()) {
            g2.setColor(bgPressed);
            setForeground(textPressed);
        } else if (model.isRollover()) {
            g2.setColor(bgHover);
            setForeground(textNormal);
        } else {
            g2.setColor(bgNormal);
            setForeground(textNormal);
        }

        // Fond arrondi
        g2.fillRoundRect(
            0, 0,
            getWidth(), getHeight(),
            ARC, ARC
        );

        g2.dispose();

        // Laisse Swing dessiner le texte
        super.paintComponent(g);
    }
}
