import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/** 
 * Represents the instructions panel of the Crossy Node game, displaying game controls and objectives.
 * It provides a back button to return to the main menu.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class InstructionsPanel extends JPanel {

    /** The background image for the instructions panel. */
    private BufferedImage background;
    /** The scale factor for the panel dimensions. */
    private final double scale = 0.5;
    /** The width of the panel. */
    private int panelWidth;
    /** The length of the panel. */
    private int panelLength;

    /** The back button for navigating back to the main menu. */
    private JButton backButton = new MyButton("BACK", 250, 40);

    /** The font for the title text. */
    private Font titleFont;

    /**
     * Constructs a new InstructionsPanel, initializing the background image, panel dimensions, title font, and back button.
     * The panel is set to a null layout, allowing for absolute positioning of components.
     * The back button is positioned at the bottom center of the panel.
     */
    public InstructionsPanel() {
        this.setLayout(null);
        this.background = this.loadImage("images/menu/background.png");
        this.panelWidth = (int) (background.getWidth() * scale);
        this.panelLength = (int) (background.getHeight() * scale);

        this.titleFont = loadFont("fonts/title_font.ttf");

        this.add(backButton);
        this.backButton.setBounds((this.panelWidth - 250) / 2, this.panelLength - 60, 250, 40);

        this.setPreferredSize(new Dimension(this.panelWidth, this.panelLength));
    }

    /**
     * Loads an image from the specified file path and returns it as a BufferedImage.
     * If the image cannot be loaded, an IllegalStateException is thrown. 
     * 
     * @param path the file path of the image to load
     * @return the loaded BufferedImage
     * @throws IllegalStateException if the image cannot be loaded
     * @throws IOException if an I/O error occurs while reading the image file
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
     * Loads a font from the specified file path and returns it as a Font object.
     * If the font cannot be loaded, an IllegalStateException is thrown.
     * 
     * @param path the file path of the font to load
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

    /**  
     * Paints the instructions panel, including the background, title, instructions box, controls, and objectives.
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
        this.drawInstructionsBox(g2);
        this.drawControls(g2);
        this.drawObjectives(g2);

        g2.dispose();

        g2.dispose();
    }

    /**
     * Draws the background image of the instructions panel, scaling it to fit the panel dimensions.
     * A semi-transparent black overlay is drawn on top of the background for better contrast with the text.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0, this.getWidth(), this.getHeight(), this);

        g.setColor(new Color(0, 0, 0, 100));
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
    }

    /**
     * Returns the back button of the instructions panel.
     * 
     * @return the back button
     */
    public JButton getBackButton() {
        return this.backButton;
    }

    /**
     * Draws the title of the instructions panel, including a small game name, main title, and a gold divider line.
     * The title is centered horizontally on the panel.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawTitle(Graphics g) {
        // Small game name
        g.setFont(this.backButton.getFont().deriveFont(14f));
        g.setColor(Color.LIGHT_GRAY);

        String subtitle = "CROSSY NODE";
        FontMetrics metrics = g.getFontMetrics();

        int x = (this.getWidth() - metrics.stringWidth(subtitle)) / 2;

        g.drawString(subtitle, x, 23);

        // Main title
        g.setFont(this.titleFont.deriveFont(65f));
        metrics = g.getFontMetrics();

        String title = "HOW TO PLAY";

        x = (this.getWidth() - metrics.stringWidth(title)) / 2;
        int y = 90;

        // Shadow
        g.setColor(Color.BLACK);
        g.drawString(title, x, y + 4);

        // Title
        g.setColor(Color.WHITE);
        g.drawString(title, x, y);

        // Gold divider
        g.setColor(new Color(244, 209, 117));

        int lineWidth = 250;
        int lineX = (this.getWidth() - lineWidth) / 2;

        g.fillRect(lineX, y + 15, lineWidth, 2);
    }

    /**
     * Draws the instructions box on the panel, which contains the controls and objectives sections.
     * The box is drawn with a semi-transparent black background and a white border, with a vertical 
     * line dividing the controls and objectives sections.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawInstructionsBox(Graphics g) {
        int x = 30;
        int y = 120;
        int width = this.panelWidth - 60;
        int height = this.backButton.getY() - y - 20;

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(x, y, width, height);

        g.setColor(new Color(255, 255, 255, 100));
        g.drawRect(x, y, width, height);

        g.drawLine(this.panelWidth / 2, y + 15, this.panelWidth / 2, y + height - 15);
    }

    /**
     * Draws the controls section within the instructions box.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawControls(Graphics g) {
        int x = 50;
        int y = 180;
        int spacing = 40;

        g.setFont(this.backButton.getFont().deriveFont(26f));
        g.setColor(new Color(244, 209, 117));
        g.drawString("CONTROLS", x, y - 20);

        String[] keys = {"ARROWS", "B", "D", "R", "ESC"};

        String[] descriptions = {
            "Move chicken",
            "Toggle BFS hint",
            "Toggle Dijkstra hint",
            "Restart after game ends",
            "Pause / Resume"
        };

        for (int i = 0; i < keys.length; i++) {
            this.drawKey(g, keys[i], x, y, 85, 30);

            g.setFont(this.backButton.getFont().deriveFont(16f));
            g.setColor(Color.WHITE);

            FontMetrics metrics = g.getFontMetrics();

            int textY = y + (30 + metrics.getAscent() - metrics.getDescent()) / 2;

            g.drawString(descriptions[i], x + 100, textY);

            y += spacing;
        }
    }

    /**
     * Draws the objectives section within the instructions box, listing the main goals of the game.
     * 
     * @param g the Graphics object used for drawing
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawObjectives(Graphics g) {
        int x = this.panelWidth / 2 + 25;
        int y = 180;
        int spacing = 40;

        g.setFont(this.backButton.getFont().deriveFont(26f));
        g.setColor(new Color(244, 209, 117));
        g.drawString("OBJECTIVES", x, y - 20);

        String[] objectives = {
            "Reach the goal safely.",
            "Avoid moving cars.",
            "Cross rivers using logs and lily pads.",
            "Collect coins along the way.",
            "Use pathfinding hints when needed."
        };

        g.setFont(this.backButton.getFont().deriveFont(16f));

        for (String objective : objectives) {
            g.setColor(new Color(244, 209, 117));
            g.fillRect(x, y + 10, 6, 6);

            // Objective description
            g.setColor(Color.WHITE);
            g.drawString(objective, x + 18, y + 20);

            y += spacing;
    }
}

    /**
     * Draws a key representation for the controls section, including a rectangle with the key label centered inside.
     * 
     * @param g the Graphics object used for drawing
     * @param key the label of the key to draw
     * @param x the x-coordinate of the top-left corner of the key rectangle
     * @param y the y-coordinate of the top-left corner of the key rectangle
     * @param width the width of the key rectangle
     * @param height the height of the key rectangle
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    private void drawKey(Graphics g, String key, int x, int y, int width, int height) {

        g.setColor(new Color(119, 123, 115));
        g.fillRect(x, y, width, height);

        g.setColor(Color.BLACK);
        g.drawRect(x, y, width, height);

        g.setColor(new Color(196, 200, 186));
        g.fillRect(x + 2, y + 2, width - 3, 2);

        g.setFont(this.backButton.getFont().deriveFont(18f));
        g.setColor(Color.WHITE);

        FontMetrics metrics = g.getFontMetrics();

        int textX = x + (width - metrics.stringWidth(key)) / 2;
        int textY = y + (height + metrics.getAscent() - metrics.getDescent()) / 2;

        g.drawString(key, textX, textY);
    }
}