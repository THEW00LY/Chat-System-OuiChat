package UI;

import javax.swing.*;
import java.awt.*;

public class ChatBubble extends JPanel {

    private static final int ARC = 16;

    public ChatBubble(JComponent content, Color bg) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        content.setOpaque(false);
        add(content, BorderLayout.CENTER);

        this.background = bg;
    }

    private Color background;

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(background);
        g2.fillRoundRect(
            0, 0,
            getWidth(), getHeight(),
            ARC, ARC
        );

        g2.dispose();
    }
}
