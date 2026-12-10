import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

public class GamePanel extends JPanel {

    private final World world;
    private final int ROWS = 25;
    private final int COLS = 15;
    private final int tileSize = 35;
    private final int panelWidth = tileSize * COLS;
    private final int panelLength = tileSize * ROWS;

    public GamePanel(World world) {
        this.setPreferredSize(new Dimension(panelWidth, panelLength));
        this.world = world;
    }

    public int getPixelX(int col) {
        return col * this.tileSize;
    }

    public int getPixelY(int row) {
        return this.panelLength - ((row + 1) * this.tileSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int row = 0; row < this.ROWS; row++) {
            for (int col = 0; col < this.COLS; col++) {
                int x = col * this.tileSize;
                int y = row * this.tileSize;

                g.setColor(Color.BLACK);
                g.fillRect(x, y, this.tileSize, this.tileSize);
                g.setColor(Color.WHITE);
                g.drawRect(x, y, this.tileSize, this.tileSize);
            }
        }
    }
}