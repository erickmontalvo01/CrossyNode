import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.File;

public class PausePanel extends JPanel {

    private final int panelWidth;
    private final int panelLength;
    
    private final int buttonWidth = 250;
    private final int buttonHeight = 40;

    private JButton resumeButton = new MyButton("RESUME", this.buttonWidth, this.buttonHeight);
    private JButton restartButton = new MyButton("RESTART", this.buttonWidth, this.buttonHeight);
    private JButton mainMenuButton = new MyButton("MAIN MENU", this.buttonWidth, this.buttonHeight);
    private JButton exitButton = new MyButton("EXIT GAME", this.buttonWidth, this.buttonHeight);

    private Font titleFont;

    public PausePanel(int panelWidth, int panelLength) {

        this.panelWidth = panelWidth;
        this.panelLength = panelLength;

        this.setLayout(null);
        this.setOpaque(false);

        this.addButtons();

        this.titleFont = loadFont("fonts/title_font.ttf");

    }

    public JButton getResumeButton() {
        return this.resumeButton;
    }

    public JButton getRestartButton() {
        return this.restartButton;
    }

    public JButton getMainMenuButton() {
        return this.mainMenuButton;
    }

    public JButton getExitButton() {
        return this.exitButton;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(new Color(0, 0, 0, 165));
        g.fillRect(0, 0, getWidth(), getHeight());

        this.drawTitle(g);
        this.drawEscapeInstructions(g);
    }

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

    private void drawEscapeInstructions(Graphics g) {
        g.setFont(this.resumeButton.getFont().deriveFont(16f));
        g.setColor(Color.WHITE);

        String text = "Press ESC to resume";

        FontMetrics metrics = g.getFontMetrics();

        int x = (this.getWidth() - metrics.stringWidth(text)) / 2;
        int y = this.exitButton.getY() + this.buttonHeight + 30;

        g.drawString(text, x, y);
    }

    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }
}