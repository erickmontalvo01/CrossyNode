import javax.swing.*;
import java.awt.CardLayout;
import java.awt.Dimension;

public class MyFrame extends JFrame {

    private final CardLayout layout;
    private final JPanel container;
    private final MenuPanel menuPanel;
    private final GamePanel gamePanel;

    public MyFrame(MenuPanel menuPanel, GamePanel gamePanel) {
        this.layout = new CardLayout();
        this.container = new JPanel(this.layout);
        this.menuPanel = menuPanel;
        this.gamePanel = gamePanel;

        this.menuPanel.setPreferredSize(new Dimension(gamePanel.getPanelWidth(), gamePanel.getPanelLength()));
        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.container.add(this.menuPanel, "MENU");
        this.container.add(this.gamePanel, "GAME");
        this.add(container);

        this.menuPanel.getPlayButton().addActionListener(e -> {
            this.showGame();
        });

        this.pack();
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setVisible(true);

    }

    public void showMenu() {
        this.gamePanel.stopTimers();
        this.layout.show(container, "MENU");
    }

    public void showGame() {
        this.layout.show(container, "GAME");
        this.gamePanel.startTimers();
    }

}