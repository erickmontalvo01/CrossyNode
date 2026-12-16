import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.File;

/**
 * A panel representing the pause menu in the game. It is displayed when the game is paused and provides 
 * options for the player to resume, restart, return to the main menu, or exit the game.
 * The panel is semi-transparent and overlays the game screen, allowing the player to see the 
 * game in the background while interacting with the pause menu.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class PausePanel extends JPanel {

    /** Width of the panel */
    private final int panelWidth;
    /** Length of the panel */
    private final int panelLength;
    
    /** Width of each button */
    private final int buttonWidth = 250;
    /** Height of each button */
    private final int buttonHeight = 40;

    /** Button to resume the game */
    private JButton resumeButton = new MyButton("RESUME", this.buttonWidth, this.buttonHeight);
    /** Button to restart the game */
    private JButton restartButton = new MyButton("RESTART", this.buttonWidth, this.buttonHeight);
    /** Button to return to the main menu */
    private JButton mainMenuButton = new MyButton("MAIN MENU", this.buttonWidth, this.buttonHeight);
    /** Button to exit the game */
    private JButton exitButton = new MyButton("EXIT GAME", this.buttonWidth, this.buttonHeight);

    /** Font for the title */
    private Font titleFont;

    /**
     * Constructs a PausePanel with the specified width and length. 
     * Initializes the panel's layout, adds buttons, and loads the title font.
     * 
     * @param panelWidth the width of the panel
     * @param panelLength the length of the panel
     */
    public PausePanel(int panelWidth, int panelLength) {

        this.panelWidth = panelWidth;
        this.panelLength = panelLength;

        this.setLayout(null);
        this.setOpaque(false);

        this.addButtons();

        this.titleFont = loadFont("fonts/title_font.ttf");

    }

    /**
     * Returns the resume button of the pause panel.
     * 
     * @return the resume button
     */
    public JButton getResumeButton() {
        return this.resumeButton;
    }

    /**
     * Returns the restart button of the pause panel.
     * 
     * @return the restart button
     */
    public JButton getRestartButton() {
        return this.restartButton;
    }

    /**
     * Returns the main menu button of the pause panel.
     * 
     * @return the main menu button
     */
    public JButton getMainMenuButton() {
        return this.mainMenuButton;
    }

    /**
     * Returns the exit button of the pause panel.
     * 
     * @return the exit button
     */
    public JButton getExitButton() {
        return this.exitButton;
    }

    /** 
     * Paints the pause panel, including a semi-transparent overlay, the title, and instructions for resuming the game.
     * 
     * @param g the Graphics object used for drawing
     * @see JPanel#paintComponent(Graphics)
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(new Color(0, 0, 0, 165));
        g.fillRect(0, 0, getWidth(), getHeight());

        this.drawTitle(g);
        this.drawEscapeInstructions(g);
    }

    /**
     * Helper method to add all the buttons to the pause panel and sets their positions based on the panel's dimensions.
     * The buttons are arranged vertically with equal spacing between them.
     * The buttons are centered horizontally within the panel.
     * 
     */
    private void addButtons() {
        this.add(this.resumeButton);
        this.add(this.restartButton);
        this.add(this.mainMenuButton);
        this.add(this.exitButton);

        int spacing = 10;
        int totalHeight = (4 * buttonHeight) + (3 * spacing);

        int x = (panelWidth - buttonWidth) / 2;
        int y = (panelLength - totalHeight) / 2;

        this.resumeButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
        y += this.buttonHeight + spacing;
        this.restartButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
        y += this.buttonHeight + spacing;
        this.mainMenuButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
        y += this.buttonHeight + spacing;
        this.exitButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
    }

    /**
     * Draws the title "PAUSED" at the top of the pause panel. The title is centered horizontally and positioned above the buttons.
     * A shadow effect is applied to the title for better visibility against the semi-transparent background.
     * 
     * @param g the Graphics object used for drawing
     * @see JPanel#paintComponent(Graphics)
     */
    private void drawTitle(Graphics g) {
        g.setFont(this.titleFont.deriveFont(60f));
        g.setColor(Color.BLACK);
        
        FontMetrics metrics = g.getFontMetrics();
        String title = "PAUSED";
        int textWidth = metrics.stringWidth(title);

        int x = (this.getWidth() - textWidth) / 2;
        int y = this.resumeButton.getY() - 30;
        
        //draw title shadow
        g.drawString(title, x, y + 6);

        //draw title over shadow in white
        g.setColor(Color.WHITE);        
        g.drawString(title, x, y);
    }

    /**
     * Draws the escape instructions at the bottom of the pause panel. The instructions are centered horizontally and positioned below the buttons.
     * 
     * @param g the Graphics object used for drawing
     * @see JPanel#paintComponent(Graphics)
     */
    private void drawEscapeInstructions(Graphics g) {
        g.setFont(this.resumeButton.getFont().deriveFont(16f));
        g.setColor(Color.WHITE);

        String text = "Press ESC to resume";

        FontMetrics metrics = g.getFontMetrics();

        int x = (this.getWidth() - metrics.stringWidth(text)) / 2;
        int y = this.exitButton.getY() + this.buttonHeight + 30;

        g.drawString(text, x, y);
    }

    /**
     * Loads a font from the specified file path. If the font cannot be loaded, an IllegalStateException is thrown.
     * 
     * @param path the file path to the font file
     * @return the loaded Font object
     * @throws IllegalStateException if the font cannot be loaded
     */
    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }
}