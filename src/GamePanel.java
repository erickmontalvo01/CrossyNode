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

    public Color getTileColor(Node.TileType type){
        return switch(type){
            case Node.TileType.GRASS -> Color.GREEN;
            case Node.TileType.ROAD -> Color.GRAY;
            case Node.TileType.RIVER -> Color.BLUE;
            case Node.TileType.START -> Color.WHITE;
            case Node.TileType.GOAL -> Color.YELLOW;
        };
    }

    public void drawTerrain(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        Color color = getTileColor(node.getTileType());

        g.setColor(color);
        g.fillRect(x, y, this.tileSize, this.tileSize);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, this.tileSize, this.tileSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for(Node node : this.world.getGraph().getNodes()){
            this.drawTerrain(g, node);
        }
    }

}