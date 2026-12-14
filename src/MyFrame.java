import javax.swing.*;
import java.awt.CardLayout;

public class MyFrame extends JFrame {

    private final CardLayout layout;
    private final JPanel container;
    private final MenuPanel menuPanel;
    private final InstructionsPanel instructionsPanel;
    private final CreditsPanel creditsPanel;
    private final GamePanel gamePanel;

    public MyFrame(MenuPanel menuPanel, GamePanel gamePanel, InstructionsPanel instructionsPanel, CreditsPanel creditsPanel) {
        this.layout = new CardLayout();
        this.container = new JPanel(this.layout);
        this.menuPanel = menuPanel;
        this.gamePanel = gamePanel;
        this.instructionsPanel = instructionsPanel;
        this.creditsPanel = creditsPanel;

        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.addFramesToContainer();
        this.add(container);

        this.bindMenuButtons();
        this.bindInstructionButtons();
        this.bindCreditButtons();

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

    public void bindMenuButtons() {
        this.menuPanel.getPlayButton().addActionListener(e -> {
            this.showGame();
        });

        this.menuPanel.getHowToPlayButton().addActionListener(e -> {
            this.layout.show(container, "INSTRUCTIONS");
        });

        this.menuPanel.getCreditsButton().addActionListener(e -> {
            this.layout.show(container, "CREDITS");
        });

        this.menuPanel.getExitButton().addActionListener(e -> {
            this.exitGame();
        });
    }

    private void addFramesToContainer() {
        this.container.add(this.menuPanel, "MENU");
        this.container.add(this.gamePanel, "GAME");
        this.container.add(this.instructionsPanel, "INSTRUCTIONS");
        this.container.add(this.creditsPanel, "CREDITS");
    }

    private void bindInstructionButtons() {
        this.instructionsPanel.getBackButton().addActionListener(e -> {
            this.layout.show(container, "MENU");
        });
    }

    private void bindCreditButtons() {
        this.creditsPanel.getBackButton().addActionListener(e -> {
            this.layout.show(container, "MENU");
        });
    }

}