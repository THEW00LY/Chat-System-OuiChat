package UI;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

public class TabbedPaneCustomUI extends BasicTabbedPaneUI {

    private final TabbedPaneCustom tab;
    private final int ARC = 12; // arrondi des onglets

    public TabbedPaneCustomUI(TabbedPaneCustom tab) {
        this.tab = tab;
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        tabAreaInsets.left = 10;
        tabAreaInsets.right = 10;
        contentBorderInsets = new Insets(0, 0, 0, 0);
    }

    @Override
    protected Insets getTabInsets(int tabPlacement, int tabIndex) {
        return new Insets(5, 20, 5, 20);
    }

    @Override
    protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                  int x, int y, int w, int h, boolean isSelected) {
        // On ne peint pas de bordure
    }

    @Override
    protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                       int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
        // Pas de focus par défaut
    }

    @Override
    protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < tabPane.getTabCount(); i++) {
            paintTabBackground(g2, i, i == selectedIndex);
        }

        g2.dispose();
    }
    @Override
    protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                    int x, int y, int w, int h, boolean isSelected) {
    }

    private void paintTabBackground(Graphics2D g2, int index, boolean isSelected) {
        Rectangle rec = getTabBounds(tabPane, index);
        Color color = isSelected ? tab.getSelectedColor() : tab.getUnselectedColor();

        g2.setColor(color);
        g2.fillRoundRect(rec.x + 2, rec.y + 2, rec.width - 4, rec.height - 4, ARC, ARC);

        // Texte
        g2.setFont(tabPane.getFont());
        FontMetrics fm = g2.getFontMetrics();
        String title = tabPane.getTitleAt(index);
        int textWidth = fm.stringWidth(title);
        int textHeight = fm.getAscent();
        int tx = rec.x + (rec.width - textWidth) / 2;
        int ty = rec.y + (rec.height + textHeight) / 2 - 2;

        g2.setColor(isSelected ? Color.WHITE : Color.LIGHT_GRAY);
        g2.drawString(title, tx, ty);
    }

    @Override
    protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // fond du contenu arrondi
        int width = tabPane.getWidth();
        int height = tabPane.getHeight();
        int tabHeight = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);

        RoundRectangle2D background = new RoundRectangle2D.Double(
                0, tabHeight, width, height - tabHeight, ARC, ARC
        );

        g2.setColor(new Color(29, 29, 29)); // même gris que ton UI
        g2.fill(background);

        g2.dispose();
    }
}
