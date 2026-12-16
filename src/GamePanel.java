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
import java.awt.FontFormatException;


/**
 * Represents the main game panel, responsible for displaying the game world
 * and managing player input, animations, timers, and game interface elements.
 *
 * Handles rendering of terrain, objects, the player, coins, and traversal
 * hints, as well as pausing, restarting, and displaying game results.
 *
 * @author Erick Montalvo, Gabe Nathe
 * @version 1.0
 */
public class GamePanel extends JPanel {

    //
    private World world;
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
    private final Font titleFont = loadFont("fonts/title_font.ttf");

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

    /**
     * Represents the possible animation states of the player.
     */
    private enum AnimationState {
        IDLE, HOP, RIVER_DEATH, CAR_DEATH, VICTORY;
    }

    /**
     * Constructs the game panel and initializes the game world, graphical
     * components, image resources, keyboard bindings, and animation timers.
     *
     * Sets up the pause panel and button, initializes time-aware traversals,
     * and prepares the panel for gameplay.
     */
    public GamePanel() {
        this.setLayout(null);
        this.setPreferredSize(new Dimension(panelWidth, panelLength));

        this.createWorld();
        this.timeTraversals = new TimeAwareTraversals(this.world);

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

    /**
     * Returns the number of rows in the game world.
     *
     * @return the total number of rows.
     */
    public int getRows(){
        return this.ROWS;
    }

    /**
     * Returns the number of columns in the game world.
     *
     * @return the total number of columns.
     */
    public int getCols(){
        return this.COLS;
    }

    /**
     * Returns the pixel width of the game panel.
     *
     * @return the panel width in pixels.
     */
    public int getPanelWidth() {
        return this.panelWidth;
    }

    /**
     * Returns the pixel height of the game panel.
     *
     * @return the panel height in pixels.
     */
    public int getPanelLength() {
        return this.panelLength;
    }

    /**
     * Converts a column coordinate into its corresponding horizontal pixel position.
     *
     * @param col the column coordinate.
     * @return the horizontal pixel position.
     */
    public int getPixelX(int col) {
        return col * this.tileSize;
    }

    /**
     * Converts a row coordinate into its corresponding vertical pixel position,
     * accounting for the current camera position.
     *
     * @param row the row coordinate.
     * @return the vertical pixel position.
     */
    public int getPixelY(int row) {
        int visibleRow = row - cameraRow;

        return this.panelLength - ((visibleRow+1) * this.tileSize);
    }

    /**
     * Returns the pause panel associated with this game panel.
     *
     * @return the pause panel.
     */
    public PausePanel getPausePanel() {
        return this.pausePanel;
    }

    /**
     * Returns the current animation frame for the specified terrain type.
     *
     * @param type the terrain type whose image should be retrieved.
     * @return the current image frame for the specified terrain type.
     */
    public BufferedImage getTileImage(Node.TileType type){
        BufferedImage[] frames = this.terrainFrames.get(type);

        return frames[this.environmentFrame % frames.length];

    }

    /**
     * Returns the current animation frame for the specified tile object.
     *
     * @param object the tile object whose image should be retrieved.
     * @return the current image frame, or null if no image is registered
     * for the specified object.
     */
    public BufferedImage getTileObjectImage(Node.TileObject object){
        BufferedImage[] frames = this.objectFrames.get(object);

        if(frames == null){
            return null;
        }
        return frames[this.environmentFrame % frames.length];
    }

    /**
     * Draws the terrain image for the specified node at its corresponding
     * screen position.
     *
     * @param g the graphics context used for drawing.
     * @param node the node whose terrain should be drawn.
     */
    private void drawTerrain(Graphics g, Node node){
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        BufferedImage image = getTileImage(node.getTileType());
        g.drawImage(image, x, y, this.tileSize, this.tileSize, this);
       // g.setColor(Color.BLACK);
        //g.drawRect(x, y, this.tileSize, this.tileSize);
    }

    /**
     * Draws the tile object at the specified node, if an image is available.
     * Adjusts the drawing position and dimensions for cars and logs to
     * account for their appearance and movement direction.
     *
     * @param g the graphics context used for drawing.
     * @param node the node whose tile object should be drawn.
     */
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

    /**
     * Draws an animated coin at the specified node if the node contains one.
     *
     * @param g the graphics context used for drawing.
     * @param node the node whose coin should be drawn.
     */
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

    /**
     * Draws the player at their current position using the current animation frame.
     *
     * @param g the graphics context used for drawing.
     */
    private void drawPlayer(Graphics g){
        Node node = world.getPlayerPosition();
        int x = getPixelX(node.getCol());
        int y = getPixelY(node.getRow());
        g.drawImage(this.getCurrentAnimation()[this.currentFrame], x+1, y, this.tileSize - 5, this.tileSize, this);
    }

    /**
     * Draws the visible portion of the game world, including terrain, tile
     * objects, coins, the player, traversal hints, and game status elements.
     * Uses nearest-neighbor interpolation to preserve the pixel-art appearance
     * of the game images.
     *
     * @param g the graphics context used for painting the component.
     */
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

        if (this.world.getGameStatus() == World.Status.PLAYING) {
            this.drawHUD(g2);
        }

        g2.dispose();
    }

    /**
     * Loads the sprite sheets used for terrain, tile objects, player animations,
     * and coin animations.
     */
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

    /**
     * Loads an image from the specified file path.
     *
     * @param path the file path of the image.
     * @return the loaded image.
     * @throws IllegalStateException if the image cannot be loaded or its format
     * is unsupported.
     */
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

    /**
     * Loads a sprite sheet and separates it into individual animation frames.
     * Frames are extracted horizontally from left to right.
     *
     * @param path the file path of the sprite sheet.
     * @param frameWidth the width of each animation frame in pixels.
     * @param frameHeight the height of each animation frame in pixels.
     * @param frameCount the number of frames to extract.
     * @return an array containing the extracted animation frames.
     */
    private BufferedImage[] loadSpriteSheet(String path, int frameWidth, int frameHeight, int frameCount){
        BufferedImage sheet = this.loadImage(path);
        BufferedImage[] frames = new BufferedImage[frameCount];
        for(int i = 0; i<frameCount; i++){
            frames[i] = sheet.getSubimage(i*frameWidth, 0, frameWidth, frameHeight);
        }
        return frames;
    }

    /**
     * Loads a TrueType font from the specified file path.
     *
     * @param path the file path of the font.
     * @return the loaded font.
     * @throws IllegalStateException if the font cannot be loaded or its format
     * is invalid.
     */
    private Font loadFont(String path) {
        try {
            return Font.createFont(
                Font.TRUETYPE_FONT, new File(path)
            );
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }

    /**
     * Sets up the keyboard bindings used to control player movement, restart
     * the game, toggle traversal hints, and pause the game.
     */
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

    /**
     * Binds a keyboard key to a player movement action in the specified direction.
     * Prevents movement while paused, when the game is over, or while another
     * movement is being processed. Updates the game state, camera, traversal
     * hints, and player animation after the movement attempt.
     *
     * @param key the keyboard key used to trigger the movement.
     * @param action the name associated with the keyboard action.
     * @param direction the direction in which the player should move.
     */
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

    /**
     * Binds the release of a movement key to re-enable player movement.
     *
     * @param key the movement key whose release should re-enable movement.
     */
    private void bindMovementRelease(String key){
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released " + key), "release " + key);

        this.getActionMap().put("release " + key, new AbstractAction(){
            @Override public void actionPerformed(ActionEvent e){
                canMove = true;
            }
        });
    }

    /**
     * Binds a keyboard key to the game restart action.
     * Prevents restarting while the game is paused.
     *
     * @param key the keyboard key used to restart the game.
     * @param action the name associated with the keyboard action.
     */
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

    /**
     * Binds a keyboard key to toggle the corresponding traversal hint.
     * Calculates the path when the hint is enabled and clears the path
     * when the hint is disabled. Does nothing while the game is paused.
     *
     * @param key the keyboard key used to toggle the hint.
     * @param action the name associated with the keyboard action.
     */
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

    /**
     * Binds a keyboard key to the pause toggle action.
     *
     * @param key the keyboard key used to pause or resume the game.
     * @param action the name associated with the keyboard action.
     */
    public void bindPauseKey(String key, String action) {
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), action);

        this.getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                GamePanel.this.togglePause();
            }
        });
    }

    /**
     * Draws the game-over result screen.
     *
     * @param g the graphics context used for drawing.
     */
    private void drawGameOver(Graphics g) {
        this.drawResultScreen(g, false);
    }

    /**
     * Draws the player and the appropriate result screen or animation
     * based on the current game status.
     *
     * @param g the graphics context used for drawing.
     */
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

    /**
     * Draws the player and the victory result screen.
     *
     * @param g the graphics context used for drawing.
     */
    private void drawVictory(Graphics g) {
        this.drawPlayer(g);
        this.drawResultScreen(g, true);
    }

    /**
     * Draws the game-over or victory result screen, including the result title,
     * message, coin statistics, and restart instructions.
     *
     * @param g the graphics context used for drawing.
     * @param victory true to display the victory screen; false to display
     * the game-over screen.
     */
    private void drawResultScreen(Graphics g, boolean victory) {

        Color accent = victory
            ? new Color(244, 209, 117)
            : new Color(240, 132, 120);

        String title = victory ? "VICTORY!" : "GAME OVER";

        String heading = victory
            ? "GOAL REACHED"
            : "RUN ENDED";

        String message = victory
            ? "You made it across!"
            : "Every crossing counts.";

        // Darken the gameplay background
        g.setColor(new Color(0, 0, 0, 145));
        g.fillRect(0, 0, this.panelWidth, this.panelLength);

        // Results box dimensions
        int width = (int) (this.panelWidth * 0.86);
        int height = 300;

        int x = (this.panelWidth - width) / 2;
        int y = (this.panelLength - height) / 2;

        // Box shadow
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(x + 5, y + 5, width, height);

        // Box background
        g.setColor(new Color(27, 32, 28, 240));
        g.fillRect(x, y, width, height);

        // Border and accent
        g.setColor(accent);
        g.drawRect(x, y, width, height);
        g.fillRect(x, y, width, 5);

        Font bodyFont = this.pauseButton.getFont();

        // Small heading
        this.drawResultText(g, heading, y + 30, bodyFont.deriveFont(14f), Color.LIGHT_GRAY, width - 30);

        // Title shadow
        this.drawResultText(g, title, y + 83, this.titleFont.deriveFont(48f), Color.BLACK, width - 30);

        // Main title
        this.drawResultText(g, title, y + 79, this.titleFont.deriveFont(48f),accent, width - 30);

        // Subtitle
        this.drawResultText(g, message, y + 110, bodyFont.deriveFont(16f), Color.WHITE, width - 30);

        // First divider
        g.setColor(new Color(255, 255, 255, 70));
        g.drawLine(x + 20, y + 125, x + width - 20, y + 125);

        // Coin statistics
        this.drawResultText(g, "COINS COLLECTED", y + 151, bodyFont.deriveFont(14f), accent, width - 30);

        this.drawResultCoins(g, y + 160);

        // Second divider
        g.setColor(new Color(255, 255, 255, 70));
        g.drawLine(x + 20, y + 215, x + width - 20, y + 215);

        // Restart instructions
        this.drawResultText(g, "[ R ] PLAY AGAIN", y + 250, bodyFont.deriveFont(20f), Color.WHITE, width - 30);

        this.drawResultText(g, "[ ESC ] PAUSE MENU", y + 278, bodyFont.deriveFont(14f), Color.LIGHT_GRAY, width - 30);
    }

    /**
     * Draws centered text using the specified font and color. Reduces the
     * font size as needed to fit the text within the maximum width.
     *
     * @param g the graphics context used for drawing.
     * @param text the text to display.
     * @param y the vertical pixel position of the text baseline.
     * @param font the font used to draw the text.
     * @param color the text color.
     * @param maxWidth the maximum allowed width of the text in pixels.
     */
    private void drawResultText(Graphics g, String text, int y, Font font, Color color, int maxWidth) {

        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics();

        while (metrics.stringWidth(text) > maxWidth && font.getSize2D() > 8f) {

            font = font.deriveFont(font.getSize2D() - 1f);
            g.setFont(font);
            metrics = g.getFontMetrics();
        }

        g.setColor(color);

        int x = (this.panelWidth - metrics.stringWidth(text)) / 2;

        g.drawString(text, x, y);
    }

    /**
     * Draws the player's collected coin count alongside a coin image,
     * centered horizontally on the result screen.
     *
     * @param g the graphics context used for drawing.
     * @param y the vertical pixel position at which the coin display begins.
     */
    private void drawResultCoins(Graphics g, int y) {

        int coinSize = 45;
        int spacing = 10;

        String coins = String.valueOf(this.world.getPlayer().getCoins());

        g.setFont(this.pauseButton.getFont().deriveFont(32f));
        g.setColor(Color.WHITE);

        FontMetrics metrics = g.getFontMetrics();

        int totalWidth = coinSize + spacing + metrics.stringWidth(coins);

        int x = (this.panelWidth - totalWidth) / 2;

        g.drawImage(this.coinFrames[0], x, y, coinSize, coinSize, this);

        int textY = y + (coinSize + metrics.getAscent() - metrics.getDescent()) / 2;

        g.drawString(coins, x + coinSize + spacing, textY);
    }

    /**
     * Advances the current player animation by one frame. Repeats the idle
     * animation and returns other animations to the idle state after their
     * final frame has been displayed.
     */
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

    /**
     * Changes the player's animation state, resets the animation frame to zero,
     * and restarts the animation timer using the delay associated with the
     * selected state.
     *
     * @param state the animation state to display.
     */
    private void setAnimationState(AnimationState state){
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

    /**
     * Returns the player's current animation state.
     *
     * @return the current animation state.
     */
    private AnimationState getAnimationState(){
        return this.animationState;
    }

    /**
     * Returns the animation frame array associated with the current
     * player animation state.
     *
     * @return the frames for the current animation.
     */
    private BufferedImage[] getCurrentAnimation(){
        return switch(this.animationState){
            case IDLE -> this.idleFrames;
            case HOP -> this.hopFrames;
            case RIVER_DEATH -> this.riverDeathFrames;
            case CAR_DEATH -> this.carDeathFrames;
            case VICTORY -> this.victoryFrames;
        };
    }

    /**
     * Initializes the animation and log movement timers. The animation timer
     * advances player animations, while the log timer periodically moves logs
     * and recalculates active traversal hints.
     */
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

    /**
     * Initializes the timer responsible for advancing terrain, object,
     * and coin animation frames.
     */
    private void setUpEnvironmentTimer() {
        this.environmentTimer = new Timer(300, e -> {
            this.environmentFrame++;
            this.repaint();
        });
    }

    /**
     * Starts the animation and environment timers. Starts the log movement
     * timer only if the game is currently in progress.
     */
    public void startTimers() {
        this.animationTimer.start();
        this.environmentTimer.start();

        if (world.getGameStatus() == World.Status.PLAYING) {
            this.logTimer.start();
        }
    }

    /**
     * Stops the animation, environment, and log movement timers.
     */
    public void stopTimers() {
        this.animationTimer.stop();
        this.environmentTimer.stop();
        this.logTimer.stop();
    }

    /**
     * Updates the camera position to keep the player within the visible
     * portion of the game world. Keeps the camera within the world's
     * row boundaries.
     */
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

    /**
     * Calculates the quickest time-aware path from the player's current
     * position to the goal using breadth-first search.
     */
    private void calcBfsHint(){
        bfsHintPath = timeTraversals.getQuickestPathAware();
    }

    /**
     * Calculates the least-cost time-aware path from the player's current
     * position to the goal using Dijkstra's algorithm.
     */
    private void calcDijkstraHint(){
        dijkstraHintPath = timeTraversals.getSafestPathAware();
    }

    /**
     * Draws a colored overlay on each visible node in the specified
     * traversal path.
     *
     * @param g the graphics context used for drawing.
     * @param path the list of nodes representing the traversal path.
     * @param color the color used to highlight the path.
     */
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

    /**
     * Returns the pause button displayed on the game panel.
     *
     * @return the pause button.
     */
    public JButton getPauseButton() {
        return this.pauseButton;
    }

    /**
     * Returns the World object associated with this game panel.
     *
     * @return the current game world.
     */
    public World getWorld() {
        return this.world;
    }

    /**
     * Pauses the game by stopping all timers, hiding the pause button,
     * and displaying the pause panel.
     */
    public void pauseGame() {
        this.paused = true;
        this.stopTimers();

        this.pauseButton.setVisible(false);
        this.pausePanel.setVisible(true);

        this.repaint();
    }

    /**
     * Resumes the game by re-enabling player movement, hiding the pause
     * panel, displaying the pause button, and restarting the appropriate timers.
     */
    public void resumeGame() {
        this.paused = false;
        this.canMove = true;

        this.pauseButton.setVisible(true);
        this.pausePanel.setVisible(false);

        this.startTimers();
        this.repaint();
    }

    /**
     * Toggles the game's paused state by either pausing or resuming gameplay.
     */
    public void togglePause() {
        if (this.paused) {
            this.resumeGame();
        } else {
            this.pauseGame();
        }
    }

    /**
     * Restarts the game by resetting the world, camera, animation state,
     * and traversal hints. Creates a new world if the player previously
     * achieved victory; otherwise, resets the existing world.
     * Reinitializes time-aware traversals and resumes gameplay.
     */
    public void restartGame() {
        if (this.world.getVictory()) {
            this.createWorld();
        }
        this.timeTraversals = new TimeAwareTraversals(this.world);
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

    /**
     * Creates a new game world using the WorldBuilder.
     */
    private void createWorld() {
        this.world = WorldBuilder.createWorld();
    }

    /**
     * Draws the heads-up display showing the player's current coin count.
     *
     * @param g the graphics context used for drawing.
     */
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