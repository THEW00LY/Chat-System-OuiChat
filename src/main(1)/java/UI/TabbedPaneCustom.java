package UI;

import java.awt.Color;
import javax.swing.JTabbedPane;

public class TabbedPaneCustom extends JTabbedPane {

    private Color selectedColor = Color.decode("#7fdb82"); // vert moderne
    private Color unselectedColor = Color.decode("#3a3a3a"); // gris foncé

    public TabbedPaneCustom() {
        setBackground(Color.decode("#ffffff")); // fond général
        setForeground(Color.LIGHT_GRAY);
        setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        setUI(new TabbedPaneCustomUI(this));
    }

    public Color getSelectedColor() {
        return selectedColor;
    }

    public void setSelectedColor(Color selectedColor) {
        this.selectedColor = selectedColor;
        repaint();
    }

    public Color getUnselectedColor() {
        return unselectedColor;
    }

    public void setUnselectedColor(Color unselectedColor) {
        this.unselectedColor = unselectedColor;
        repaint();
    }
}
