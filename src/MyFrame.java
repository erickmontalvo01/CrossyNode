import javax.swing.*;
import java.awt.CardLayout;
import java.awt.Image;
import java.awt.Taskbar;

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
        this.configureIcon();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.addFramesToContainer();
        this.add(container);

        this.bindMenuButtons();
        this.bindInstructionButtons();
        this.bindCreditButtons();
        this.bindPauseButtons();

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

        this.gamePanel.resumeGame();
    }

    public void exitGame() {
        this.gamePanel.stopTimers();
        this.dispose();
    }

    public void bindMenuButtons() {
        this.menuPanel.getPlayButton().addActionListener(e -> {
            this.showGame();
        });

        this.menuPanel.getHowToPlayButton().addActionListener(e -> {
            this.showInstructions();
        });

        this.menuPanel.getCreditsButton().addActionListener(e -> {
            this.showCredits();
        });

        this.menuPanel.getExitButton().addActionListener(e -> {
            this.exitGame();
        });
    }

    private void showInstructions() {
        this.layout.show(container, "INSTRUCTIONS");
        this.container.setPreferredSize(instructionsPanel.getPreferredSize());
        this.pack();
        this.setLocationRelativeTo(null);
    }

    private void showCredits() {
        this.layout.show(container, "CREDITS");
        this.container.setPreferredSize(creditsPanel.getPreferredSize());
        this.pack();
        this.setLocationRelativeTo(null);
    }

    private void addFramesToContainer() {
        this.container.add(this.menuPanel, "MENU");
        this.container.add(this.gamePanel, "GAME");
        this.container.add(this.instructionsPanel, "INSTRUCTIONS");
        this.container.add(this.creditsPanel, "CREDITS");
    }

    private void bindInstructionButtons() {
        this.instructionsPanel.getBackButton().addActionListener(e -> {
            this.showMenu();
        });
    }

    private void bindCreditButtons() {
        this.creditsPanel.getBackButton().addActionListener(e -> {
            this.showMenu();
        });
    }

    private void bindPauseButtons() {
        this.gamePanel.getPausePanel().getMainMenuButton().addActionListener(e -> {
            this.showMenu();
        });

        this.gamePanel.getPausePanel().getRestartButton().addActionListener(e -> {
            this.gamePanel.restartGame();
        });

        this.gamePanel.getPausePanel().getExitButton().addActionListener(e -> {
            this.exitGame();
        });
    }

    private void configureIcon() {
        Image icon = new ImageIcon("images/menu/app_icon.png").getImage();

        this.setIconImage(icon);

        // macOS Dock icon
        if (Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();

            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                taskbar.setIconImage(icon);
            }
        }
    }

}