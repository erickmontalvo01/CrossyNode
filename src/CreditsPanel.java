import javax.imageio.ImageIO;
import javax.swing.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class CreditsPanel extends JPanel {

    private final BufferedImage background;
    private final double scale = 0.5;

    private final int panelWidth;
    private final int panelLength;

    private final JButton backButton = new MyButton("BACK", 250, 40);

    private final Font titleFont;
    private final Font bodyFont;

    private final Color gold = new Color(244, 209, 117);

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

    public JButton getBackButton() {
        return this.backButton;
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
        this.drawCredits(g2);

        g2.dispose();
    }

    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0,this.getWidth(), this.getHeight(), this);

        // Translucent black overlay
        g.setColor(new Color(0, 0, 0, 165));
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
    }

    private void drawTitle(Graphics g) {
        Font font = this.titleFont.deriveFont(Math.min(100f, this.panelLength * 0.18f));

        this.drawCenteredText(g, "CROSSY NODE", (int) (this.panelLength * 0.10), this.bodyFont.deriveFont(16f), Color.LIGHT_GRAY);

        int y = (int) (this.panelLength * 0.23);

        // Title shadow
        this.drawCenteredText(g, "CREDITS", y + 6, font, Color.BLACK);

        // Title
        this.drawCenteredText(g, "CREDITS", y, font, Color.WHITE);
    }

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

    private void drawCenteredText(Graphics g, String text, int y, Font font, Color color) {

        g.setFont(font);
        g.setColor(color);

        FontMetrics metrics = g.getFontMetrics();

        int x = (this.getWidth() - metrics.stringWidth(text)) / 2;

        g.drawString(text, x, y);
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
}