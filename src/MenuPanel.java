import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.FontFormatException;
import java.awt.Desktop;
import java.net.URI;

/**
 * MenuPanel class represents the main menu panel of the game.
 * It extends JPanel and provides the user interface for the main menu.
 * The panel includes buttons for starting the game, viewing instructions,
 * viewing credits, and exiting the game. It also displays the game title and version number.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class MenuPanel extends JPanel {

    /** The width of each button in the menu. */
    private int buttonWidth = 250;
    /** The height of each button in the menu. */
    private int buttonHeight = 40;

    /** The button to start the game. */
    private JButton playButton = new MyButton("PLAY", this.buttonWidth, this.buttonHeight);
    /** The button to view how to play. */
    private JButton howToPlayButton = new MyButton("HOW TO PLAY", this.buttonWidth, this.buttonHeight);
    /** The button to view credits. */
    private JButton creditsButton = new MyButton("CREDITS", this.buttonWidth, this.buttonHeight);
    /** The button to exit the game. */
    private JButton exitButton = new MyButton("EXIT", this.buttonWidth, this.buttonHeight);

    /** The button to view the game on GitHub. */
    private JButton githubButton = new JButton("View on GitHub");

    /** The background image for the menu. */
    private BufferedImage background;
    /** The scale factor for the panel dimensions. */
    private final double scale = 0.5;

    /** The width of the panel. */
    private int panelWidth;
    /** The length of the panel. */
    private int panelLength;

    /** The font for the title text. */
    private Font titleFont;

    /**
     * Constructs a new MenuPanel with the specified dimensions and background image.
     * The panel is initialized with a custom layout, fonts, and buttons for user interaction.
     */
    public MenuPanel() {
        this.setLayout(null);

        this.titleFont = loadFont("fonts/title_font.ttf");
        this.background = loadImage("images/menu/background.png");

        this.panelWidth = (int)(this.background.getWidth() * scale);
        this.panelLength = (int)(this.background.getHeight() * scale);
        this.setPreferredSize(new Dimension(this.panelWidth, this.panelLength));

        this.addButtons();
        this.configureGithubButton();
    }

    /**
     * Returns the play button of the menu panel.
     * 
     * @return the play button
     */
    public JButton getPlayButton() {
        return this.playButton;
    }

    /**
     * Returns the how to play button of the menu panel.
     * 
     * @return the how to play button
     */
    public JButton getHowToPlayButton() {
        return this.howToPlayButton;
    }

    /**
     * Returns the credits button of the menu panel.
     * 
     * @return the credits button
     */
    public JButton getCreditsButton() {
        return this.creditsButton;
    }

    /**
     * Returns the exit button of the menu panel.
     * 
     * @return the exit button
     */
    public JButton getExitButton() {
        return this.exitButton;
    }

    /**
     * Loads an image from the specified file path. If the image cannot be loaded, an IllegalStateException is thrown.
     * Also throws an IOException if the image format is unsupported.
     * 
     * @param path the file path of the image to load
     * @return the loaded image
     * @throws IllegalStateException if the image cannot be loaded
     * @throws IOException if the image format is unsupported
     */
    public BufferedImage loadImage(String path) {
        try {
            BufferedImage image = ImageIO.read(new File(path));
            if (image == null) {
                throw new IOException("Unsupported image format.");
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Could not load file: " + path, e);
        }
    }

    /**
     * Draws the background image of the menu panel.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0, this.getWidth(), (int) this.getHeight(), this);
    }

    /**
     * Paints the component.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        this.drawBackground(g2);
        this.drawTitle(g2);
        this.drawVersionNumber(g2);

        g2.dispose();
    }

    /**
     * Loads a font from the specified file path.
     * 
     * @param path the file path of the font to load
     * @return the loaded font
     * @throws IllegalStateException if the font cannot be loaded
     */
    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }

    /**
     * Draws the title of the menu panel.
     * 
     * @param g the Graphics object used for drawing
     */
    private void drawTitle(Graphics g) {
        g.setFont(this.titleFont.deriveFont(130f));
        g.setColor(Color.BLACK);
        
        FontMetrics metrics = g.getFontMetrics();
        String title = "CROSSY NODE";
        int textWidth = metrics.stringWidth(title);

        int x = (this.getWidth() - textWidth) / 2;
        int y = (int) (this.getHeight() * 0.23);

        //draw title shadow
        g.drawString(title, x, y + 6);

        //draw title over shadow in white
        g.setColor(Color.WHITE);        
        g.drawString(title, x, y);

    }

    /**
     * Adds the buttons to the menu panel and sets their positions and sizes.
     */
    private void addButtons() {

        this.add(this.playButton);
        this.add(this.howToPlayButton);
        this.add(this.creditsButton);
        this.add(this.exitButton);

        int x = (this.panelWidth - this.buttonWidth) / 2;
        int y = 200;
        int spacing = 10;

        this.playButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
        y += this.buttonHeight + spacing;
        this.howToPlayButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
        y += this.buttonHeight + spacing;
        this.creditsButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
        y += this.buttonHeight + spacing;
        this.exitButton.setBounds(x, y, this.buttonWidth, this.buttonHeight);
    
    }

    /**
     * Draws the version number of the game at the bottom left corner of the menu panel.
     * 
     * @param g the Graphics object used for drawing
     */
    private void drawVersionNumber(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(playButton.getFont().deriveFont(18f));

        int x = 10;
        int y = this.panelLength - 10;

        g.drawString("Crossy Node v1.0", x, y);
    }

    /**
     * Configures the GitHub button by setting its appearance, position, and action listener.
     * When clicked, the button opens the GitHub repository in the default web browser.
     */
    private void configureGithubButton() {
        this.githubButton.setBorderPainted(false);
        this.githubButton.setContentAreaFilled(false);
        this.githubButton.setOpaque(false);
        this.githubButton.setFocusPainted(false);
        this.githubButton.setBorder(BorderFactory.createEmptyBorder());

        this.githubButton.setForeground(Color.WHITE);
        this.githubButton.setFont(playButton.getFont().deriveFont(18f));
        this.githubButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ImageIcon icon = new ImageIcon("images/menu/github_icon.png");

        Image scaled = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);

        this.githubButton.setIcon(new ImageIcon(scaled));
        this.githubButton.setIconTextGap(8);

        // Position text beside logo
        this.githubButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        this.githubButton.setVerticalTextPosition(SwingConstants.CENTER);
        this.githubButton.setHorizontalAlignment(SwingConstants.RIGHT);

        // Position button
        int width = 200;
        int height = 30;

        int x = this.panelWidth - width - 10;
        int y = this.panelLength - height;

        this.githubButton.setBounds(x, y, width, height);

        // Open GitHub repository
        this.githubButton.addActionListener(e -> {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                try {
                    Desktop.getDesktop().browse(URI.create("https://github.com/erickmontalvo01/CrossyNode"));
                } catch (IOException err) {
                    JOptionPane.showMessageDialog(this, "Could not open repository.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Opening websites is not supported.");
            }
        });

        this.add(this.githubButton);
    }
}