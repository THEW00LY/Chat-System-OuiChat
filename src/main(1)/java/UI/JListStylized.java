package UI;

import javax.swing.*;
import java.awt.*;

public class JListStylized<E> extends JList<E> {

    private final Color bgColor          = Color.WHITE;
    private final Color textColor        = Color.decode("#212121");


    public JListStylized(DefaultListModel<E> model) {
        super(model);

        setCellRenderer(new ModernCellRenderer());
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setBackground(bgColor);
        setForeground(textColor);
        setFont(new Font("SansSerif", Font.PLAIN, 14));
    }

    // Renderer custom pour chaque cellule
    private class ModernCellRenderer extends DefaultListCellRenderer {
        private static final int ARC = 12;
        private final Color selectionColor = Color.decode("#7fdb82");
        private final Color textColor = Color.BLACK;
        private final Color selectionText = Color.WHITE;

        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            list.setBackground(Color.decode("#1d1d1d"));

            // On récupère le JLabel fourni par Swing
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);

            // Style du texte
            label.setForeground(isSelected ? selectionText : textColor);
            label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            label.setFont(new Font("SansSerif", Font.PLAIN, 14));

            // Fond arrondi pour chaque cellule
            label.setOpaque(false); // on peint le fond nous-même
            label = new JLabel(value.toString()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

                    g2.setColor(isSelected ? selectionColor : Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);

                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            return label;
        }
    }

}
