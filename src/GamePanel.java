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
    private TimeAwareTraversals timeTraversals;
    private final int ROWS = WorldBuilder.getRows();
    private final int COLS = WorldBuilder.getCols();
    private final int visibleRows = 15;
    private final int visibleCols = COLS;
    private int cameraRow = 0;
    private final Rectangle screensize = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    private final int tileSize = Math.min(((int) (screensize.width * 0.9))/visibleCols, ((int) (screensize.height*0.9))/visibleRows);
    private final int panelLength = tileSize * visibleRows;
    private final int panelWidth = tileSize * visibleCols;

    private PausePanel pausePanel;
    private JButton pauseButton = new MyButton("II", 45, 45);
    private boolean paused = false;

    //EnumMaps for terrain and object images
    private final Map<Node.TileType, BufferedImage[]> terrainFrames;
    private final Map<Node.TileObject, BufferedImage[]> objectFrames;

    //player animation arrays
    private BufferedImage[] idleFrames;
    private BufferedImage[] hopFrames;
    private BufferedImage[] riverDeathFrames;
    private BufferedImage[] carDeathFrames;
    private BufferedImage[] victoryFrames;

    //coin animation array
    private BufferedImage[] coinFrames;

    //
    private Timer animationTimer;
    private Timer environmentTimer;
    private Timer logTimer;
    private int currentFrame = 0;
    private int environmentFrame = 0;
    private AnimationState animationState = AnimationState.IDLE;

    //
    private List<Node> bfsHintPath = new ArrayList<>();
    private List<Node> dijkstraHintPath = new ArrayList<>();
    private boolean bfsActive = false;
    private boolean dijkstraActive = false;
    private boolean canMove = true;

    private enum AnimationState {
        IDLE, HOP, RIVER_DEATH, CAR_DEATH, VICTORY;
    }

    public GamePanel(World world) {
        this.setLayout(null);
        this.setPreferredSize(new Dimension(panelWidth, panelLength));

        this.world = world;
        this.timeTraversals = new TimeAwareTraversals(world);

        this.terrainFrames = new EnumMap<>(Node.TileType.class);
        this.objectFrames = new EnumMap<>(Node.TileObject.class);

        this.pausePanel = new PausePanel(this.panelWidth, this.panelLength);
        this.pausePanel.setBounds(0, 0, this.panelWidth, this.panelLength);
        this.add(this.pausePanel);
        this.setComponentZOrder(this.pausePanel, 0);
        this.pausePanel.setVisible(false);
        this.add(this.pauseButton);
        this.pauseButton.setBounds(3, 3, 45, 45);
        this.pauseButton.addActionListener(e -> {
            this.togglePause();
        });

        this.pausePanel.getResumeButton().addActionListener(e -> {
            this.resumeGame();
        });

        this.loadImages();
        this.setUpKeyBindings();
        this.setUpTimer();
        this.setUpEnvironmentTimer();
    }

    public int getRows(){
        return this.ROWS;
    }

    public int getCols(){
        return this.COLS;
    }

    public int getPanelWidth() {
        return this.panelWidth;
    }

    public int getPanelLength() {
        return this.panelLength;
    }

    public int getPixelX(int col) {
        return col * this.tileSize;
    }

    public int getPixelY(int row) {
        int visibleRow = row - cameraRow;

        return this.panelLength - ((visibleRow+1) * this.tileSize);
    }

    public PausePanel getPausePanel() {
        return this.pausePanel;
    }

    public BufferedImage getTileImage(Node.TileType type){
        BufferedImage[] frames = this.terrainFrames.get(type);

        return frames[this.environmentFrame % frames.length];

    }

    public BufferedImage getTileObjectImage(Node.TileObject object){
        BufferedImage[] frames = this.objectFrames.get(object);

        if(frames == null){
            return null;
        }

        return frames[this.environmentFrame % frames.length];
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

        Node.TileObject object = node.getTileObject();
        BufferedImage image = getTileObjectImage(node.getTileObject());

        if(image != null){
            if(object == Node.TileObject.CAR){
                if(node.getRow() % 2 == 0){
                    g.drawImage(image, x+7+tileSize, y-8, -(this.tileSize+15), this.tileSize+15, this);
                    
                }
                else{
                    g.drawImage(image, x-7, y-8, this.tileSize+15, this.tileSize+15, this);
                }
            }
            else if(object == Node.TileObject.LOG){
                g.drawImage(image, x+this.tileSize, y, -this.tileSize, this.tileSize, this);
            } else{
                g.drawImage(image, x, y, this.tileSize, this.tileSize, this);
            }
        }
    }

    private void drawCoin(Graphics g, Node node){
        if(!node.hasCoin()){
            return;
        }
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());

        BufferedImage image = coinFrames[this.environmentFrame % this.coinFrames.length];

        int size = (int) Math.round(this.tileSize*0.55);

        g.drawImage(image, x+(size/3), y+(size/3), size, size, this);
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
                if(!node.getTileObject().equals(Node.TileObject.CAR)){
                    this.drawTileObject(g2, node);
                    if(node.hasCoin()){
                        this.drawCoin(g2, node);
                    }
                } else {
                    if(node.hasCoin()){
                        this.drawCoin(g2, node);
                    }
                    this.drawTileObject(g2, node);
                }
            }

        }

        if (bfsActive) {
            drawHintPath(g2, bfsHintPath, new Color(255, 255, 0, 100));
        }
        if (dijkstraActive) {
            drawHintPath(g2, dijkstraHintPath, new Color(255, 0, 0, 100));
        }
        
        this.drawGameStatus(g2);
        this.drawHUD(g2);

        g2.dispose();
    }

    private void loadImages() {
        //terrain animations
        this.terrainFrames.put(Node.TileType.GRASS, loadSpriteSheet("images/terrain/grass_idle_sheet.png", 256, 256, 8));
        this.terrainFrames.put(Node.TileType.RIVER, loadSpriteSheet("images/terrain/river_idle_sheet.png", 256, 256, 8));
        this.terrainFrames.put(Node.TileType.ROAD, loadSpriteSheet("images/terrain/road_idle_sheet.png", 256, 256, 8));
        this.terrainFrames.put(Node.TileType.START, loadSpriteSheet("images/terrain/start_idle_sheet.png", 256, 256, 8));
        this.terrainFrames.put(Node.TileType.GOAL, loadSpriteSheet("images/terrain/goal_idle_sheet.png", 256, 256, 8));

        //object animations
        this.objectFrames.put(Node.TileObject.TREE, loadSpriteSheet("images/objects/tree_idle_sheet.png", 256, 256, 8));
        this.objectFrames.put(Node.TileObject.CAR, loadSpriteSheet("images/objects/car_idle_sheet.png", 256, 256, 8));
        this.objectFrames.put(Node.TileObject.LILYPAD, loadSpriteSheet("images/objects/lilypad_idle_sheet.png", 256, 256, 8));
        this.objectFrames.put(Node.TileObject.LOG, loadSpriteSheet("images/objects/log_idle_sheet.png", 256, 256, 8));

        //player animations
        this.idleFrames = loadSpriteSheet("images/player/chicken_idle_sheet.png", 256, 256, 4);
        this.hopFrames = loadSpriteSheet("images/player/chicken_hop_sheet.png", 256, 256, 6);
        this.riverDeathFrames = loadSpriteSheet("images/player/chicken_splash_sheet.png", 256, 256, 6);
        this.carDeathFrames = loadSpriteSheet("images/player/chicken_collision_sheet.png", 256, 256, 6);
        this.victoryFrames = loadSpriteSheet("images/player/chicken_victory_sheet.png", 256, 256, 8);
        
        //coin animations
        this.coinFrames = loadSpriteSheet("images/player/coin_aligned.png", 256, 256, 8);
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
        bindPauseKey("ESCAPE", "pauseGame");
    }

    private void bindKey(String key, String action, World.Direction direction){
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e){
                if (paused) {
                    return;
                }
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

                if (world.getGameStatus() == World.Status.DEAD && GamePanel.this.world.getPlayerPosition().getTileType() == Node.TileType.RIVER) {
                    GamePanel.this.setAnimationState(AnimationState.RIVER_DEATH);
                }

                if (world.getGameStatus() == World.Status.DEAD && GamePanel.this.world.getPlayerPosition().getTileObject() == Node.TileObject.CAR) {
                    GamePanel.this.setAnimationState(AnimationState.CAR_DEATH);
                }

                if (world.getGameStatus() == World.Status.VICTORY) {
                    GamePanel.this.setAnimationState(AnimationState.VICTORY);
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
            case VICTORY -> {
                if (this.animationState == AnimationState.VICTORY) {
                    this.drawPlayer(g);
                } else {
                    this.drawVictory(g);
                }
            }

            case DEAD -> {
                if (this.animationState == AnimationState.CAR_DEATH || this.animationState == AnimationState.RIVER_DEATH) {

                    this.drawPlayer(g);

                } else {
                    this.drawGameOver(g);
                }
            }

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
                if (paused) {
                    return;
                }
                GamePanel.this.restartGame();
            }
        });
    }

    private void bindTraversalHintKey(String key, String action){

        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction(){
            @Override public void actionPerformed(ActionEvent e){
                if (paused) {
                    return;
                }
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
            case RIVER_DEATH -> {
                if (this.currentFrame == this.riverDeathFrames.length - 1) {
                    this.setAnimationState(AnimationState.IDLE);
                } else {
                    this.currentFrame++;
                }
            }
            case CAR_DEATH -> {
                if (this.currentFrame == this.carDeathFrames.length - 1) {
                    this.setAnimationState(AnimationState.IDLE);
                } else {
                    this.currentFrame++;
                }
            }
            case VICTORY -> {
                if (this.currentFrame == this.victoryFrames.length - 1) {
                    this.setAnimationState(AnimationState.IDLE);
                } else {
                    this.currentFrame++;
                }
            }
        }
    }

    private void setUpTimer(){
        this.animationTimer = new Timer(200, e -> {
            this.updateAnimation();
            this.repaint();
        });

        this.logTimer = new Timer(1500, e -> {
            if(world.getGameStatus().equals(World.Status.PLAYING)){
                world.moveLogs(true);
                
                if(bfsActive){
                    calcBfsHint();
                }

                if(dijkstraActive){
                    calcDijkstraHint();
                }

                this.repaint();
            }
            
            if (world.getGameStatus() != World.Status.PLAYING) {
                this.logTimer.stop();
            }
        });

    }

    private void setUpEnvironmentTimer() {
        this.environmentTimer = new Timer(300, e -> {
            this.environmentFrame++;
            this.repaint();
        });

    }

    public void startTimers() {
        this.animationTimer.start();
        this.environmentTimer.start();

        if (world.getGameStatus() == World.Status.PLAYING) {
            this.logTimer.start();
        }
    }

    public void stopTimers() {
        this.animationTimer.stop();
        this.environmentTimer.stop();
        this.logTimer.stop();
    }

    public void setAnimationState(AnimationState state){
        this.animationState = state;
        this.currentFrame = 0;

        int delay = switch(state){
            case IDLE -> 200;
            case HOP -> 60;
            case RIVER_DEATH -> 60;
            case CAR_DEATH -> 60;
            case VICTORY -> 120;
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
            case RIVER_DEATH -> this.riverDeathFrames;
            case CAR_DEATH -> this.carDeathFrames;
            case VICTORY -> this.victoryFrames;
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
        bfsHintPath = timeTraversals.getQuickestPathAware();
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

    public JButton getPauseButton() {
        return this.pauseButton;
    }

    public World getWorld() {
        return this.world;
    }

    public void pauseGame() {
        this.paused = true;
        this.stopTimers();

        this.pauseButton.setVisible(false);
        this.pausePanel.setVisible(true);

        this.repaint();
    }

    public void resumeGame() {
        this.paused = false;
        this.canMove = true;

        this.pauseButton.setVisible(true);
        this.pausePanel.setVisible(false);

        this.startTimers();
        this.repaint();
    }

    public void togglePause() {
        if (this.paused) {
            this.resumeGame();
        } else {
            this.pauseGame();
        }
    }

    public void bindPauseKey(String key, String action) {
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                GamePanel.this.togglePause();
            }
        });
    }

    public void restartGame() {
        this.stopTimers();
        this.world.worldReset();

        this.cameraRow = 0;
        this.environmentFrame = 0;
        
        this.bfsActive = false; 
        this.bfsHintPath.clear();

        this.dijkstraActive = false; 
        this.dijkstraHintPath.clear();

        this.setAnimationState(AnimationState.IDLE);
        this.resumeGame();
    }

    private void drawHUD(Graphics g) {
        int width = 112;
        int height = 45;
        int padding = 3;

        int x = this.panelWidth - width - padding;
        int y = padding;

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(x, y, width, height);

        BufferedImage coin = this.coinFrames[this.environmentFrame % this.coinFrames.length];

        int coinSize = 35;
        int coinX = x + 5;
        int coinY = y + (height - coinSize) / 2;

        g.drawImage(coin, coinX, coinY, coinSize, coinSize, this);

        g.setFont(this.pauseButton.getFont().deriveFont(24f));
        g.setColor(Color.WHITE);

        String numCoins = "x " + this.world.getPlayer().getCoins();

        FontMetrics metrics = g.getFontMetrics();

        int textX = coinX + coinSize + 5;
        int textY = y + (height + metrics.getAscent() - metrics.getDescent()) / 2;

        g.drawString(numCoins, textX, textY);
    }
}