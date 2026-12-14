import javax.swing.*;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.EnumMap;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Rectangle;
import java.util.List;
import java.util.ArrayList;


public class GamePanel extends JPanel {

    //
    private final World world;
    private final int ROWS = WorldBuilder.getRows();
    private final int COLS = WorldBuilder.getCols();
    private final int visibleRows = 15;
    private final int visibleCols = COLS;
    private int cameraRow = 0;
    private final Rectangle screensize = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    private final int tileSize = Math.min(((int) (screensize.width * 0.9))/visibleCols, ((int) (screensize.height*0.9))/visibleRows);
    private final int panelLength = tileSize * visibleRows;
    private final int panelWidth = tileSize * visibleCols;

    //EnumMaps for terrain and object images
    private final Map<Node.TileType, BufferedImage> terrainImages;
    private final Map<Node.TileObject, BufferedImage> objectImages;

    //player animation arrays
    private BufferedImage[] idleFrames;
    private BufferedImage[] hopFrames;

    //tile animation arrays
    private BufferedImage[] grassFrames;
    private BufferedImage[] riverFrames;
    private BufferedImage[] startFrames;
    private BufferedImage[] endFrames;

    //object animation arrays
    private BufferedImage[] treeFrames; 
    private BufferedImage[] logFrames;
    private BufferedImage[] lilyPadFrames;
    private BufferedImage[] carFrames;

    //
    private Timer animationTimer;
    private Timer logTimer;
    private int currentFrame = 0;
    private AnimationState animationState = AnimationState.IDLE;

    //
    private List<Node> bfsHintPath = new ArrayList<>();
    private List<Node> dijkstraHintPath = new ArrayList<>();
    private boolean bfsActive = false;
    private boolean dijkstraActive = false;
    private boolean canMove = true;

    private enum AnimationState {
        IDLE, HOP, DEATH, VICTORY;
    }

    public GamePanel(World world) {
        this.setPreferredSize(new Dimension(panelWidth, panelLength));
        this.world = world;
        this.terrainImages = new EnumMap<>(Node.TileType.class);
        this.objectImages = new EnumMap<>(Node.TileObject.class);
        this.loadImages();
        this.setUpKeyBindings();
        this.setUpTimer();
    }

    public int getRows(){
        return this.ROWS;
    }

    public int getCols(){
        return this.COLS;
    }

    public int getPixelX(int col) {
        return col * this.tileSize;
    }

    public int getPixelY(int row) {
        int visibleRow = row - cameraRow;

        return this.panelLength - ((visibleRow+1) * this.tileSize);
    }

    public BufferedImage getTileImage(Node.TileType type){
        return this.terrainImages.get(type);
    }

    public BufferedImage getTileObjectImage(Node.TileObject object){
        return this.objectImages.get(object);
    }

    private void drawTerrain(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        BufferedImage image = getTileImage(node.getTileType());
        g.drawImage(image, x, y, this.tileSize, this.tileSize, this);
       // g.setColor(Color.BLACK);
        //g.drawRect(x, y, this.tileSize, this.tileSize);
    }

    private void drawTileObject(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        BufferedImage image = getTileObjectImage(node.getTileObject());

        if(image != null){
            if(image.equals(this.objectImages.get(Node.TileObject.CAR))){
                if(node.getRow() % 2 == 0){
                    g.drawImage(image, x+7+tileSize, y-8, -(this.tileSize+15), this.tileSize+15, this);
                }
                else{
                    g.drawImage(image, x-7, y-8, this.tileSize+15, this.tileSize+15, this);
                }
            }
            else if(image.equals(this.objectImages.get(Node.TileObject.LOG)) && node.getRow() % 2 == 0){
                g.drawImage(image, x+this.tileSize, y, -this.tileSize, this.tileSize, this);
            } else{
                g.drawImage(image, x, y, this.tileSize, this.tileSize, this);
            }
        }
    }

    private void drawPlayer(Graphics g){
        Node node = world.getPlayerPosition();
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        g.drawImage(this.getCurrentAnimation()[this.currentFrame], x+1, y, this.tileSize - 5, this.tileSize, this);
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        for(Node node : this.world.getGraph().getNodes()) {
            if(node.getRow() >= cameraRow && node.getRow() < cameraRow + visibleRows){
                this.drawTerrain(g2, node);
            }
        }
        for (Node node : this.world.getGraph().getNodes()) {
            if(node.getRow() >= cameraRow && node.getRow() < cameraRow + visibleRows){
            this.drawTileObject(g2, node);
            }
        }

        if (bfsActive) {
            drawHintPath(g2, bfsHintPath, new Color(255, 255, 0, 100));
        }
        if (dijkstraActive) {
            drawHintPath(g2, dijkstraHintPath, new Color(255, 0, 0, 100));
        }
        
        this.drawGameStatus(g2);

        g2.dispose();
    }

    private void loadImages() {
        //terrain images
        this.terrainImages.put(Node.TileType.GRASS, loadImage("images/terrain/grass.png"));
        this.terrainImages.put(Node.TileType.RIVER, loadImage("images/terrain/river.png"));
        this.terrainImages.put(Node.TileType.ROAD, loadImage("images/terrain/road.png"));
        this.terrainImages.put(Node.TileType.START, loadImage("images/terrain/start.png"));
        this.terrainImages.put(Node.TileType.GOAL, loadImage("images/terrain/goal.png"));

        //object images
        this.objectImages.put(Node.TileObject.TREE, loadImage("images/objects/tree.png"));
        this.objectImages.put(Node.TileObject.CAR, loadImage("images/objects/car.png"));
        this.objectImages.put(Node.TileObject.LILYPAD, loadImage("images/objects/lilypad.png"));
        this.objectImages.put(Node.TileObject.LOG, loadImage("images/objects/log.png"));

        //player animations
        this.idleFrames = loadSpriteSheet("images/player/chicken_idle_sheet.png", 256, 256, 4);
        this.hopFrames = loadSpriteSheet("images/player/chicken_hop_sheet.png", 256, 256, 6);

        //tile animations
        this.grassFrames = loadSpriteSheet("images/terrain/grass_idle_sheet.png", 256, 256, 4);
        this.riverFrames = loadSpriteSheet("images/terrain/river_idle_sheet.png", 256, 256, 4);
        this.startFrames = loadSpriteSheet("images/terrain/start_idle_sheet.png", 256, 256, 4);
        this.endFrames = loadSpriteSheet("images/terrain/goal_idle_sheet.png", 256, 256, 4);

        //object animations
        this.treeFrames = loadSpriteSheet("images/objects/tree_idle_sheet.png", 256, 256, 4);
        this.carFrames = loadSpriteSheet("images/objects/car_idle_sheet.png", 256, 256, 4);
        this.lilyPadFrames = loadSpriteSheet("images/objects/lilypad_idle_sheet.png", 256, 256, 4);
        this.logFrames = loadSpriteSheet("images/objects/log_idle_sheet.png", 256, 256, 4);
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

    private BufferedImage[] loadSpriteSheet(String path, int frameWidth, int frameHeight, int frameCount){
        BufferedImage sheet = this.loadImage(path);
        BufferedImage[] frames = new BufferedImage[frameCount];
        for(int i = 0; i<frameCount; i++){
            frames[i] = sheet.getSubimage(i*frameWidth, 0, frameWidth, frameHeight);
        }
        return frames;
    }

    private void setUpKeyBindings(){
        bindKey("UP", "moveUp", World.Direction.UP);
        bindKey("DOWN", "moveDown", World.Direction.DOWN);
        bindKey("LEFT", "moveLeft", World.Direction.LEFT);
        bindKey("RIGHT", "moveRight", World.Direction.RIGHT);
        bindMovementRelease("UP");
        bindMovementRelease("DOWN");
        bindMovementRelease("LEFT");
        bindMovementRelease("RIGHT");
        bindRestartKey("R", "restartGame");
        bindTraversalHintKey("B", "ShowBFSHint");
        bindTraversalHintKey("D", "ShowDijkstraHint");
    }

    private void bindKey(String key, String action, World.Direction direction){
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e){
                if(world.getGameStatus() != World.Status.PLAYING){
                    return;
                }
                if(!canMove){
                    return;
                }

                canMove = false;

                world.movePlayer(direction);
                if(world.getGameStatus() != World.Status.PLAYING){
                    logTimer.stop();
                }
            
                updateCamera();
                if(bfsActive){
                    calcBfsHint();
                }
                if(dijkstraActive){
                    calcDijkstraHint();
                }

                if(world.getGameStatus() == World.Status.PLAYING){
                    GamePanel.this.setAnimationState(AnimationState.HOP);
                }

                GamePanel.this.repaint();
            }
        });
    }

    private void bindMovementRelease(String key){
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released " + key), "release " + key);

        this.getActionMap().put("release " + key, new AbstractAction(){
            @Override public void actionPerformed(ActionEvent e){
                canMove = true;
            }
        });
    }

    private void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, this.panelWidth, this.panelLength);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, this.panelWidth / 10));
        FontMetrics metrics = g.getFontMetrics();
        int textWidth = metrics.stringWidth("GAME OVER");
        int y = (this.panelLength + metrics.getAscent() - metrics.getDescent()) / 2;
        g.drawString("GAME OVER", (this.panelWidth - textWidth) / 2, y);
        this.drawRestartInstruction(g);
    }

    private void drawGameStatus(Graphics g) {
        switch (world.getGameStatus()) {
            case VICTORY -> this.drawVictory(g);
            case DEAD -> this.drawGameOver(g);
            case PLAYING -> this.drawPlayer(g);
        }
    }

    private void drawVictory(Graphics g) {
        this.drawPlayer(g);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, this.panelWidth, this.panelLength);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, this.panelWidth / 10));
        FontMetrics metrics = g.getFontMetrics();
        int textWidth = metrics.stringWidth("VICTORY");
        int y = (this.panelLength + metrics.getAscent() - metrics.getDescent()) / 2;
        g.drawString("VICTORY", (this.panelWidth - textWidth) / 2, y);
        this.drawRestartInstruction(g);
    }

    private void bindRestartKey(String key, String action) {
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (world.reset()) {
                    cameraRow = 0;
                    logTimer.restart();
                    bfsActive = false; bfsHintPath.clear();
                    dijkstraActive = false; dijkstraHintPath.clear();
                    GamePanel.this.setAnimationState(AnimationState.IDLE);
                    GamePanel.this.repaint();
                }
            }
        });
    }

    private void bindTraversalHintKey(String key, String action){
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction(){
            @Override public void actionPerformed(ActionEvent e){
                if(key.equals("B")){
                    if(!bfsActive) {calcBfsHint(); bfsActive = true;}
                    else {bfsHintPath.clear(); bfsActive = false;}
                }
                else{
                    if(!dijkstraActive) { calcDijkstraHint(); dijkstraActive = true;}
                    else {dijkstraHintPath.clear(); dijkstraActive = false;}
                }
            }
        });
    }

    private void drawRestartInstruction(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, this.panelWidth / 25));
        FontMetrics metrics = g.getFontMetrics();
        int textWidth = metrics.stringWidth("Press R to restart game");
        int y = ((this.panelLength + metrics.getAscent() - metrics.getDescent()) / 2) + metrics.getAscent() * 2;
        g.drawString("Press R to restart game", (this.panelWidth - textWidth) / 2, y);
    }

    private void updateAnimation(){
        switch(this.animationState){
            case IDLE -> {
                this.currentFrame = (this.currentFrame + 1)
                    % this.idleFrames.length;
            }
            case HOP -> {
                if(this.currentFrame == this.hopFrames.length - 1){
                    this.setAnimationState(AnimationState.IDLE);
                } else {
                    this.currentFrame++;
                }
            }
            case DEATH, VICTORY -> {
                // Next lesson
            }
        }
    }

    private void setUpTimer(){
        this.animationTimer = new Timer(200, e -> {
            this.updateAnimation();
            this.repaint();
        });
        this.animationTimer.start();

        if(world.getGameStatus().equals(World.Status.PLAYING)){
            this.logTimer = new Timer(1500, e -> {
            if(world.getGameStatus().equals(World.Status.PLAYING)){
                world.moveLogs(true);
            }
            });
            if(bfsActive){
                calcBfsHint();
            }
            if(dijkstraActive){
                calcDijkstraHint();
            }
            this.repaint();

            logTimer.start();
        }
    }

    public void setAnimationState(AnimationState state){
        this.animationState = state;
        this.currentFrame = 0;

        int delay = switch(state){
            case IDLE -> 200;
            case HOP -> 60;
            case DEATH, VICTORY -> 200;
        };

        this.animationTimer.setDelay(delay);
        this.animationTimer.setInitialDelay(delay);
        this.animationTimer.restart();
    }

    public AnimationState getAnimationState(){
        return this.animationState;
    }

    private BufferedImage[] getCurrentAnimation(){
        return switch(this.animationState){
            case IDLE -> this.idleFrames;
            case HOP -> this.hopFrames;
            case DEATH -> this.idleFrames;
            case VICTORY -> this.idleFrames;
        };
    }

    private void updateCamera(){
        int playerRow = world.getPlayer().getRow();
        if(playerRow >= cameraRow + visibleRows - 9){
            cameraRow += 1;
        }
        else if(playerRow < cameraRow + visibleRows - 12){
            cameraRow -= 1;
        }
        cameraRow = Math.max(0, cameraRow);
        cameraRow = Math.min(cameraRow, ROWS-visibleRows);
    }

    private void calcBfsHint(){
        bfsHintPath = Traversals.getQuickestPath(world.getGraph(), world.getPlayerPosition(), Traversals.trackSafely);
    }

    private void calcDijkstraHint(){
        dijkstraHintPath = Traversals.dijkstra(world.getGraph(), world.getPlayerPosition(), goal -> goal.isGoal(), Traversals.trackSafely).getKey();
    }

    private void drawHintPath(Graphics g, List<Node> path, Color color){
        int x;
        int y;
        for(Node node : path){
            if(node.getRow() >= cameraRow && node.getRow() < cameraRow+visibleRows){
                x = getPixelX(node.getCol());
                y = getPixelY(node.getRow());

                g.setColor(color);
                g.fillRect(x, y, tileSize, tileSize);
            }
        }
    }
}