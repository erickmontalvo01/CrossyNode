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

public class MenuPanel extends JPanel {

    private int buttonWidth = 250;
    private int buttonHeight = 40;
    private JButton playButton = new MyButton("PLAY", this.buttonWidth, this.buttonHeight);
    private JButton howToPlayButton = new MyButton("HOW TO PLAY", this.buttonWidth, this.buttonHeight);
    private JButton creditsButton = new MyButton("CREDITS", this.buttonWidth, this.buttonHeight);
    private JButton exitButton = new MyButton("EXIT", this.buttonWidth, this.buttonHeight);

    private JButton githubButton = new JButton("View on GitHub");

    private BufferedImage background;
    private final double scale = 0.5;
    private int panelWidth;
    private int panelLength;

    private Font titleFont;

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

    public JButton getPlayButton() {
        return this.playButton;
    }

    public JButton getHowToPlayButton() {
        return this.howToPlayButton;
    }

    public JButton getCreditsButton() {
        return this.creditsButton;
    }

    public JButton getExitButton() {
        return this.exitButton;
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

    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }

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

    private void drawVersionNumber(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(playButton.getFont().deriveFont(18f));

        int x = 10;
        int y = this.panelLength - 10;

        g.drawString("Crossy Node v1.0", x, y);
    }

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