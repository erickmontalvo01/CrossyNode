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

public class InstructionsPanel extends JPanel {

    private BufferedImage background;
    private final double scale = 0.5;
    private int panelWidth;
    private int panelLength;

    private JButton backButton = new MyButton("BACK", 250, 40);

    private Font titleFont;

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
    
    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }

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

    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0, this.getWidth(), this.getHeight(), this);

        g.setColor(new Color(0, 0, 0, 100));
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
    }

    public JButton getBackButton() {
        return this.backButton;
    }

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