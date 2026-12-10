import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

public class GamePanel extends JPanel {

    private final World world;
    private final int ROWS = 7;
    private final int COLS = 5;
    private final int tileSize = 100;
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
            case GRASS -> Color.GREEN;
            case ROAD -> Color.GRAY;
            case RIVER -> Color.BLUE;
            case START -> Color.WHITE;
            case GOAL -> Color.YELLOW;
        };
    }

    public Color getTileObjectColor(Node.TileObject object){
         return switch(object){
            case CAR -> Color.RED;
            case LOG -> new Color(102, 51, 0);
            case LILYPAD -> Color.GREEN;
            case TREE -> new Color(0, 51, 0);
            case NONE -> new Color(0, 0, 0, 0);
        };
    }

    private void drawTerrain(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        Color color = getTileColor(node.getTileType());

        g.setColor(color);
        g.fillRect(x, y, this.tileSize, this.tileSize);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, this.tileSize, this.tileSize);
    }

    private void drawTileObject(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        Color color = getTileObjectColor(node.getTileObject());
        g.setColor(color);

        switch (node.getTileObject()){
            case NONE:
                break;
            case TREE:
                g.fillRect(x + 5, y + 5, this.tileSize - 10, this.tileSize - 10);
                break;
            case CAR:
                g.fillRect(x + 5, y + 5, this.tileSize - 10, this.tileSize - 10);
                break;
            case LOG:
                g.fillRect(x + 5, y + 5, this.tileSize - 10, this.tileSize - 20);
                break;
            case LILYPAD:
                g.fillOval(x + 5, y + 5, this.tileSize - 10, this.tileSize - 10);
                break;
        }
    }

    private void drawPlayer(Graphics g){
        Node node = world.getPlayerPosition();
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        g.setColor(Color.BLACK);
        g.fillOval(x + 10, y + 8, this.tileSize - 20, this.tileSize - 15);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for(Node node : this.world.getGraph().getNodes()) {
            this.drawTerrain(g, node);
        }
        for (Node node : this.world.getGraph().getNodes()) {
            this.drawTileObject(g, node);
        }
        this.drawPlayer(g);
    }

}