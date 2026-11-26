package UI;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane chatTabs;
    private JSplitPane splitPane;

    public MainFrame(DiscoveryUI discoveryUI) {
        setTitle("OuiChat");
        setSize(1000, 600);
        setMinimumSize(new Dimension(1000, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        removePanelBorders(discoveryUI);

        chatTabs = new TabbedPaneCustom();
        chatTabs.setBackground(Color.DARK_GRAY);

        // Style Discovery
        discoveryUI.setBackground(Color.DARK_GRAY);

        splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                discoveryUI,
                chatTabs
        );

        splitPane.setDividerLocation(0.35); // ≈ 30%
        splitPane.setDividerSize(0);
        splitPane.setResizeWeight(0);
        splitPane.setEnabled(false);


        add(splitPane);
        discoveryUI.setOnListClearedCallback(() -> {
            SwingUtilities.invokeLater(() -> chatTabs.removeAll());
        });
        discoveryUI.setOnBeforeRefreshCallback(this::getSelectedUsername);

        discoveryUI.setOnAfterRefreshCallback(
            this::restoreSelectionAfterRefresh
        );

    }

    public void openChat(String username, JPanel chatPanel) {
        removePanelBorders(chatPanel);
        for (int i = 0; i < chatTabs.getTabCount(); i++) {
            if (chatTabs.getTitleAt(i).equals(username)) {
                chatTabs.setSelectedIndex(i);
                return;
            }
        }
        chatTabs.addTab(username, chatPanel);
        chatTabs.setSelectedComponent(chatPanel);
    }

    public static void removePanelBorders(JPanel panel) {
        panel.setOpaque(true);
        panel.setBorder(null);
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel) removePanelBorders((JPanel) c);
        }
    }

    public void closeChat(String username) {
        for (int i = 0; i < chatTabs.getTabCount(); i++) {
            if (chatTabs.getTitleAt(i).equals(username)) {
                chatTabs.removeTabAt(i);
                return;
            }
        }
    }

    public void clearAllChats() {
        chatTabs.removeAll();
    }

    
    public boolean hasChat(String username) {
        for (int i = 0; i < chatTabs.getTabCount(); i++) {
            if (chatTabs.getTitleAt(i).equals(username)) {
                return true;
            }
        }
        return false;
    }

    private String getSelectedUsername() {
        int index = chatTabs.getSelectedIndex();
        if (index == -1) return null;
        return chatTabs.getTitleAt(index);
    }

    private boolean hasTab(String username) {
        for (int i = 0; i < chatTabs.getTabCount(); i++) {
            if (chatTabs.getTitleAt(i).equals(username)) {
                return true;
            }
        }
        return false;
    }

    private void selectLastTabIfAny() {
        int count = chatTabs.getTabCount();
        if (count > 0) {
            chatTabs.setSelectedIndex(count - 1);
        }
    }

    public void restoreSelectionAfterRefresh(String previouslySelectedUser) {
        SwingUtilities.invokeLater(() -> {

            // Cas 1 : on était sur un user qui existe encore
            if (previouslySelectedUser != null && hasTab(previouslySelectedUser)) {
                for (int i = 0; i < chatTabs.getTabCount(); i++) {
                    if (chatTabs.getTitleAt(i).equals(previouslySelectedUser)) {
                        chatTabs.setSelectedIndex(i);
                        return;
                    }
                }
            }

            // Cas 2 : sinon on va sur le dernier tab
            selectLastTabIfAny();
        });
    }

    public void selectTab(String username) {
        for (int i = 0; i < chatTabs.getTabCount(); i++) {
            if (chatTabs.getTitleAt(i).equals(username)) {
                chatTabs.setSelectedIndex(i);
                return;
            }
        }
    }



}
