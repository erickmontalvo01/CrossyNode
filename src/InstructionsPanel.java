import javax.imageio.ImageIO;
import javax.swing.*;

import java.awt.Dimension;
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

    public InstructionsPanel() {
        this.background = this.loadImage("images/menu/background.png");
        this.panelWidth = (int) (background.getWidth() * scale);
        this.panelLength = (int) (background.getHeight() * scale);

        this.add(backButton);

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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        this.drawBackground(g2);

        g2.dispose();
    }

    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0, this.getWidth(), this.getHeight(), this);
    }

    public JButton getBackButton() {
        return this.backButton;
    }
}