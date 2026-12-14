import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.CardLayout;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.Color;
import java.awt.Dimension;

public class MenuPanel extends JPanel {

    private JButton playButton;
    private BufferedImage background;
    private int panelWidth;
    private int panelLength;
    private final double scale = 0.5;

    public MenuPanel() {
        JLabel title = new JLabel("Crossy Node");
        this.playButton = new JButton("PLAY");
        this.add(title);
        this.add(playButton);
        this.background = loadImage("images/background.png");
        this.setPreferredSize(new Dimension((int)(this.background.getWidth() * scale), (int)(this.background.getHeight() * scale)));
    }

    public JButton getPlayButton() {
        return this.playButton;
    }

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

    private void drawBackground(Graphics g) {
        g.drawImage(this.background, 0, 0, this.getWidth(), (int) this.getHeight(), this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        this.drawBackground(g);
    }

    public int getPanelWidth() {
        return this.panelWidth;
    }

    public int getPanelLength() {
        return this.panelLength;
    }
 
}