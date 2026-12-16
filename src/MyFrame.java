import javax.swing.*;
import java.awt.CardLayout;
import java.awt.Image;
import java.awt.Taskbar;

/**
 * Represents the main frame of the Crossy Node game, managing different panels and their transitions.
 * It uses a CardLayout to switch between the menu, game, instructions, and credits panels.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class MyFrame extends JFrame {

    /** The layout manager for switching between panels */
    private final CardLayout layout;
    /** The container panel for holding the different panels */
    private final JPanel container;

    /** The menu panel */
    private final MenuPanel menuPanel;
    /** The instructions panel */
    private final InstructionsPanel instructionsPanel;
    /** The credits panel */
    private final CreditsPanel creditsPanel;
    /** The game panel */
    private final GamePanel gamePanel;

    /**
     * Constructs a new MyFrame with the specified panels.
     * 
     * @param menuPanel the menu panel
     * @param gamePanel the game panel
     * @param instructionsPanel the instructions panel
     * @param creditsPanel the credits panel
     */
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

    /**
     * Displays the menu panel, stops the game timers, and adjusts the frame size accordingly.
     * This method is typically called when the user navigates back to the main menu.
     * 
     * @see GamePanel#stopTimers()
     */
    public void showMenu() {
        this.layout.show(container, "MENU");

        this.container.setPreferredSize(menuPanel.getPreferredSize());

        this.pack();
        this.setLocationRelativeTo(null);

        this.gamePanel.stopTimers();
    }

    /**
     * Displays the game panel, resumes the game timers, and adjusts the frame size accordingly.
     * This method is typically called when the user starts or resumes the game.
     * 
     * @see GamePanel#resumeGame()
     */
    public void showGame() {
        this.layout.show(container, "GAME");

        this.container.setPreferredSize(gamePanel.getPreferredSize());

        this.pack();
        this.setLocationRelativeTo(null);

        this.gamePanel.resumeGame();
    }

    /**
     * Exits the game and disposes of the frame, stopping any running timers in the game panel.
     * This method is typically called when the user chooses to exit the game from the menu or pause panel.
     * 
     */
    public void exitGame() {
        this.gamePanel.stopTimers();
        this.dispose();
    }

    /**
     * Binds action listeners to the buttons in the menu panel, allowing navigation to the game, instructions, credits, or exiting the game.
     * This method sets up the interactions for the main menu buttons.
     */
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

    /**
     * Displays the instructions panel and adjusts the frame size accordingly.
     * This method is typically called when the user selects the "How to Play" option from the menu.
     */
    private void showInstructions() {
        this.layout.show(container, "INSTRUCTIONS");
        this.container.setPreferredSize(instructionsPanel.getPreferredSize());
        this.pack();
        this.setLocationRelativeTo(null);
    }

    /**
     * Displays the credits panel and adjusts the frame size accordingly.
     * This method is typically called when the user selects the "Credits" option from the menu.
     */
    private void showCredits() {
        this.layout.show(container, "CREDITS");
        this.container.setPreferredSize(creditsPanel.getPreferredSize());
        this.pack();
        this.setLocationRelativeTo(null);
    }

    /**
     * Adds the menu, game, instructions, and credits panels to the container with their respective identifiers.
     * This method sets up the CardLayout for switching between different panels in the frame.
     */
    private void addFramesToContainer() {
        this.container.add(this.menuPanel, "MENU");
        this.container.add(this.gamePanel, "GAME");
        this.container.add(this.instructionsPanel, "INSTRUCTIONS");
        this.container.add(this.creditsPanel, "CREDITS");
    }

    /**
     * Binds action listeners to the buttons in the instructions panel, allowing navigation back to the menu.
     * This method sets up the interactions for the instructions panel buttons.
     */
    private void bindInstructionButtons() {
        this.instructionsPanel.getBackButton().addActionListener(e -> {
            this.showMenu();
        });
    }

    /**
     * Binds action listeners to the buttons in the credits panel, allowing navigation back to the menu.
     * This method sets up the interactions for the credits panel buttons.
     */
    private void bindCreditButtons() {
        this.creditsPanel.getBackButton().addActionListener(e -> {
            this.showMenu();
        });
    }

    /**
     * Binds action listeners to the buttons in the pause panel, allowing navigation to the menu, restarting the game, or exiting the game.
     * This method sets up the interactions for the pause panel buttons.
     * 
     * @see GamePanel#restartGame()
     */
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

    /**
     * Configures the application icon for the frame and the macOS Dock icon.
     * This method sets the icon image for the frame and updates the Dock icon if supported.
     */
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