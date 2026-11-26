package UI;

import javax.swing.*;
import java.awt.*;

public class TextFieldStylized extends JTextField {

    private static final int ARC = 12;

    private final Color bgColor      = Color.WHITE;
    private final Color borderNormal = Color.decode("#BDBDBD");
    private final Color borderFocus  = Color.decode("#7fdb82");
    private final Color textColor    = Color.decode("#212121");

    public TextFieldStylized(int columns) {
        super(columns);

        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        setForeground(textColor);
        setCaretColor(textColor);
        setFont(new Font("SansSerif", Font.PLAIN, 14));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Fond
        g2.setColor(bgColor);
        g2.fillRoundRect(
            0, 0,
            getWidth(), getHeight(),
            ARC, ARC
        );

        g2.dispose();

        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(hasFocus() ? borderFocus : borderNormal);
        g2.drawRoundRect(
            0, 0,
            getWidth() - 1, getHeight() - 1,
            ARC, ARC
        );

        g2.dispose();
    }

    
}
