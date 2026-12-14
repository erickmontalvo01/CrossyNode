import javax.swing.*;
import java.awt.CardLayout;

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

        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.container.add(this.menuPanel, "MENU");
        this.container.add(this.gamePanel, "GAME");
        this.add(container);

        this.menuPanel.getPlayButton().addActionListener(e -> {
            this.showGame();
        });

        this.menuPanel.getExitButton().addActionListener(e -> {
            this.exitGame();
        });

        this.gamePanel.getMenuButton().addActionListener(e -> {
            this.showMenu();
        });
        

        this.setResizable(false);
        this.showMenu();
        this.setVisible(true);

    }

    public void showMenu() {
        this.layout.show(container, "MENU");

        this.container.setPreferredSize(menuPanel.getPreferredSize());

        this.pack();
        this.setLocationRelativeTo(null);

        this.gamePanel.stopTimers();
    }

    public void showGame() {
        this.layout.show(container, "GAME");

        this.container.setPreferredSize(gamePanel.getPreferredSize());

        this.pack();
        this.setLocationRelativeTo(null);

        this.gamePanel.startTimers();
    }

    public void exitGame() {
        this.dispose();
    }

}