import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * A panel representing the credits screen in the game. 
 * It displays the game's title, credits for the developers, and information about the technologies used to create the game.
 * The panel is designed to be visually appealing, with a background image, custom fonts, and centered text.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class CreditsPanel extends JPanel {

    /** The background image for the credits panel. */
    private final BufferedImage background;
    /** The scale factor for the panel dimensions. */
    private final double scale = 0.5;

    /** The width of the panel. */
    private final int panelWidth;
    /** The length of the panel. */
    private final int panelLength;

    /** The button to navigate back to the previous screen. */
    private final JButton backButton = new MyButton("BACK", 250, 40);

    /** The font used for the title text. */
    private final Font titleFont;
    /** The font used for the body text. */
    private final Font bodyFont;
    
    /** The color used for highlighting important text, such as headings. */
    private final Color gold = new Color(244, 209, 117);

    /**
     * Constructs a new CreditsPanel with the specified dimensions and background image.
     * The panel is initialized with a custom layout, fonts, and a back button for navigation.
     */
    public CreditsPanel() {
        this.background = this.loadImage("images/menu/background.png");

        this.panelWidth = (int) (background.getWidth() * scale);
        this.panelLength = (int) (background.getHeight() * scale);

        this.titleFont = this.loadFont("fonts/title_font.ttf");
        this.bodyFont = this.backButton.getFont();

        this.setLayout(null);
        this.setPreferredSize(new Dimension(panelWidth, panelLength));

        this.add(this.backButton);
        this.backButton.setBounds((this.panelWidth - 250) / 2, this.panelLength - 60, 250, 40);
    }

    /**
     * Returns the back button of the credits panel.
     * This button allows the user to navigate back to the previous screen.
     * 
     * @return the back button
     */
    public JButton getBackButton() {
        return this.backButton;
    }

    /** 
     * Paints the components of the credits panel.
     * 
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
        this.drawCredits(g2);

        g2.dispose();
    }

    /**
     * Draws the background image of the credits panel and applies a semi-transparent black overlay for better text visibility.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0,this.getWidth(), this.getHeight(), this);

        // Translucent black overlay
        g.setColor(new Color(0, 0, 0, 165));
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
    }

    /**
     * Draws the title "CROSSY NODE" and the heading "CREDITS" at the top of the credits panel.
     * The title and heading are centered horizontally and positioned above the credits information.
     * A shadow effect is applied to the heading for better visibility against the semi-transparent background.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawTitle(Graphics g) {
        Font font = this.titleFont.deriveFont(Math.min(100f, this.panelLength * 0.18f));

        this.drawCenteredText(g, "CROSSY NODE", (int) (this.panelLength * 0.10), this.bodyFont.deriveFont(16f), Color.LIGHT_GRAY);

        int y = (int) (this.panelLength * 0.23);

        // Title shadow
        this.drawCenteredText(g, "CREDITS", y + 6, font, Color.BLACK);

        // Title
        this.drawCenteredText(g, "CREDITS", y, font, Color.WHITE);
    }

    /**
     * Draws the credits information in the panel.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawCredits(Graphics g) {
        int top = (int) (this.panelLength * 0.30);
        int bottom = this.backButton.getY() - 20;

        int spacing = (bottom - top) / 6;

        // Development heading
        this.drawCenteredText(g, "DESIGN & DEVELOPMENT", top, this.bodyFont.deriveFont(18f), this.gold);

        // Developer names
        this.drawCenteredText(g, "ERICK", top + spacing, this.bodyFont.deriveFont(32f), Color.WHITE);

        this.drawCenteredText(g, "GABE", top + spacing * 2, this.bodyFont.deriveFont(32f), Color.WHITE);

        // Technology heading
        this.drawCenteredText(g, "POWERED BY", top + spacing * 3, this.bodyFont.deriveFont(18f), this.gold);

        this.drawCenteredText(g, "Java & Swing", top + spacing * 4, this.bodyFont.deriveFont(22f), Color.WHITE);

        this.drawCenteredText(g, "Graph Theory | BFS | Dijkstra", top + spacing * 5, this.bodyFont.deriveFont(16f), Color.LIGHT_GRAY);

        // Closing message
        this.drawCenteredText(g, "Thank you for playing our game.", bottom, this.bodyFont.deriveFont(16f), Color.WHITE);
    }

    /**
     * Draws the specified text centered horizontally at the given vertical position.
     * The text is drawn using the specified font and color.
     * 
     * @param g the Graphics object used for drawing
     * @param text the text to be drawn
     * @param y the vertical position where the text should be drawn
     * @param font the font to be used for the text
     * @param color the color to be used for the text
     */
    private void drawCenteredText(Graphics g, String text, int y, Font font, Color color) {

        g.setFont(font);
        g.setColor(color);

        FontMetrics metrics = g.getFontMetrics();

        int x = (this.getWidth() - metrics.stringWidth(text)) / 2;

        g.drawString(text, x, y);
    }

    /**
     * Loads an image from the specified file path. If the image cannot be loaded, an IllegalStateException is thrown.
     * 
     * @param path the file path of the image to be loaded
     * @return the loaded image
     * @throws IllegalStateException if the image cannot be loaded
     * @throws IOException if an error occurs during reading the image file
     */
    private BufferedImage loadImage(String path) {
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
     * Loads a font from the specified file path. If the font cannot be loaded, an IllegalStateException is thrown.
     * 
     * @param path the file path of the font to be loaded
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
}