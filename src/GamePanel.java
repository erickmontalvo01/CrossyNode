import javax.swing.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.EnumMap;

public class GamePanel extends JPanel {

    private final World world;
    private final int ROWS = 7;
    private final int COLS = 5;
    private final int tileSize = 100;
    private final int panelWidth = tileSize * COLS;
    private final int panelLength = tileSize * ROWS;
    private final Map<Node.TileType, BufferedImage> terrainImages;
    private final Map<Node.TileObject, BufferedImage> objectImages;
    private BufferedImage playerImage;

    public GamePanel(World world) {
        this.setPreferredSize(new Dimension(panelWidth, panelLength));
        this.world = world;
        this.terrainImages = new EnumMap<>(Node.TileType.class);
        this.objectImages = new EnumMap<>(Node.TileObject.class);
        this.loadImages();
    }

    public int getPixelX(int col) {
        return col * this.tileSize;
    }

    public int getPixelY(int row) {
        return this.panelLength - ((row + 1) * this.tileSize);
    }

    public BufferedImage getTileImage(Node.TileType type){
        return switch(type){
            case GRASS -> this.terrainImages.get(Node.TileType.GRASS);
            case ROAD -> this.terrainImages.get(Node.TileType.ROAD);
            case RIVER -> this.terrainImages.get(Node.TileType.RIVER);
            case START -> this.terrainImages.get(Node.TileType.START);
            case GOAL -> this.terrainImages.get(Node.TileType.GOAL);
        };
    }

    public BufferedImage getTileObjectImage(Node.TileObject object){
         return switch(object){
            case CAR -> this.objectImages.get(Node.TileObject.CAR);
            case LOG -> this.objectImages.get(Node.TileObject.LOG);
            case LILYPAD -> this.objectImages.get(Node.TileObject.LILYPAD);
            case TREE -> this.objectImages.get(Node.TileObject.TREE);
            case NONE -> null;
        };
    }

    private void drawTerrain(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        BufferedImage image = getTileImage(node.getTileType());
        g.drawImage(image, x, y, this.tileSize, this.tileSize, this);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, this.tileSize, this.tileSize);
    }

    private void drawTileObject(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        BufferedImage image = getTileObjectImage(node.getTileObject());

        if(image != null){
            g.drawImage(image, x+5, y+5, this.tileSize - 10, this.tileSize - 10, this);
        }
        /*switch (node.getTileObject()){
            case NONE:
                break;
            case TREE:
                g.drawImage(image, x + 5, y + 5, this.tileSize - 10, this.tileSize - 10, this);
                break;
            case CAR:
                g.drawImage(image, x + 5, y + 5, this.tileSize - 10, this.tileSize - 10, this);
                break;
            case LOG:
                g.drawImage(image, x + 5, y + 5, this.tileSize - 10, this.tileSize - 20, this);
                break;
            case LILYPAD:
                g.drawImage(image, x + 5, y + 5, this.tileSize - 10, this.tileSize - 10, this);
                break;
        }*/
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

    private void loadImages() {
        this.terrainImages.put(Node.TileType.GRASS, loadImage("images/terrain/grass.png"));
        this.terrainImages.put(Node.TileType.RIVER, loadImage("images/terrain/river.png"));
        this.terrainImages.put(Node.TileType.ROAD, loadImage("images/terrain/road.png"));
        this.terrainImages.put(Node.TileType.START, loadImage("images/terrain/start.png"));
        this.terrainImages.put(Node.TileType.GOAL, loadImage("images/terrain/goal.png"));

        this.objectImages.put(Node.TileObject.TREE, loadImage("images/objects/tree.png"));
        this.objectImages.put(Node.TileObject.CAR, loadImage("images/objects/car.png"));
        this.objectImages.put(Node.TileObject.LILYPAD, loadImage("images/objects/lilypad.png"));
        this.objectImages.put(Node.TileObject.LOG, loadImage("images/objects/log.png"));

        this.playerImage = loadImage("images/player/chicken.png");
    }

    private BufferedImage loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            throw new IllegalStateException("Could not load file: " + path, e);
        }
    }

}