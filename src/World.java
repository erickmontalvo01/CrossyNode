import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Represents the game world, coordinating the graph, player, and game state.
 * Handles player movement, car and log movement, collision checks, and
 * other operations that control the progression of the game.
 *
 * @author Erick Montalvo, Gabe Nathe
 * @version 1.0
 */
public class World {

    private final Graph graph;
    private Node start;
    private Node goal;
    private Player player = new Player();
    private int turnCounter;
    private boolean victory = false;
    private int numCols;
    private int numRows;

    /**
     * Represents the 4 possible directions of player movement.
     */
    enum Direction {
        UP, DOWN, LEFT, RIGHT;
        Direction() {}
    }

    /**
     * Represents the 3 possible states that the game could be in.
     */
    enum Status {
        PLAYING, DEAD, VICTORY;
        Status() {}
    }

    /**
     * Constructs a World using the specified graph and grid dimensions.
     * Initializes the start and goal nodes, places the player at the start,
     * and initializes the turn counter.
     *
     * @param graph the graph representing the game world.
     * @param numRows the number of rows in the game world.
     * @param numCols the number of columns in the game world.
     */
    public World(Graph graph, int numRows, int numCols) {
        this.graph = graph;
        this.setStart();
        this.setGoal();
        this.setPlayer();
        this.numRows = numRows;
        this.numCols = numCols;
        this.turnCounter = 0;
    }

    /**
     * Returns the graph representing the game world.
     *
     * @return the world's graph.
     */
    public Graph getGraph() {
        return this.graph;
    }

    /**
     * Places the player at the world's start node by updating their row
     * and column coordinates.
     */
    public Node getGoal() {
        return this.goal;
    }

    public void setPlayer() {
        player.setRow(start.getRow());
        player.setCol(start.getCol());
    }

    /**
     * Sets the world's start node to the start node designated by the graph.
     */
    public void setStart() {
        this.start = this.graph.getStart();
    }

    /**
     * Sets the world's goal node to the goal node designated by the graph.
     */
    public void setGoal() {
        this.goal = this.graph.getGoal();
    }

    /**
     * Attempts to move the player in the specified direction. Movement is
     * prevented if the destination is outside the graph or blocked by a tree.
     * After a successful movement, moves all cars and checks the player's
     * new position for victory, death, or coin collection. Does nothing if
     * the game is already over or victory has been achieved.
     *
     * @param dir the direction in which the player should move.
     * @throws NullPointerException if dir is null while the game is active.
     */
    public void movePlayer(Direction dir) {
        if (this.isGameOver() || this.getVictory()) {
            return;
        }
        if (dir == null) {
            throw new NullPointerException("Invalid direction.");
        }
        int prevTurn = this.turnCounter;
        if (dir.equals(Direction.UP)) moveUp();
        if (dir.equals(Direction.DOWN)) moveDown();
        if (dir.equals(Direction.LEFT)) moveLeft();
        if (dir.equals(Direction.RIGHT)) moveRight();
        if(prevTurn < this.turnCounter){
            this.moveCars();
            this.checkPlayerPosition();
        }
    }  

    /**
     * Checks whether the goal is reachable from the specified node
     * using depth-first search that only traverses safe edges.
     *
     * @param node the node from which to check goal connectivity.
     * @return true if the goal is reachable; false otherwise.
     */
    public boolean goalConnected(Node node) {
        List<Node> order = Traversals.dfs(this.graph, node, Traversals.trackSafely);
        return this.containsGoal(order);
    }

    /**
     * Checks whether the goal is reachable from the player's current
     * position using depth-first search that only traverses safe edges.
     *
     * @return true if the goal is reachable; false otherwise.
     */
    public boolean canWin() {
        Node startPosition = this.getPlayerPosition();
        List<Node> order = Traversals.dfs(this.graph, startPosition, Traversals.trackSafely);
        return this.containsGoal(order);
    }

    /**
     * Returns all road nodes reachable from the world's start node
     * through graph traversal.
     *
     * @return a list of reachable road nodes.
     */
    public List<Node> getRoadTiles(){
        List<Node> order = Traversals.dfs(this.graph, this.start);
        List<Node> roads = new ArrayList<>();
        for (Node node : order){
            if(node.getTileType().equals(Node.TileType.ROAD)){
                roads.add(node);
            }
        }
        return roads;
    }

    /**
     * Returns all river nodes reachable from the world's start node
     * through graph traversal.
     *
     * @return a list of reachable road nodes.
     */
    public List<Node>getWaterTiles(){
        List<Node> order = Traversals.dfs(this.graph, this.start);
        List<Node> waterTiles = new ArrayList<>();
        for (Node node : order){
            if(node.getTileType().equals(Node.TileType.RIVER)){
                waterTiles.add(node);
            }
        }
        return waterTiles;
    }

    /**
     * Returns all reachable nodes eligible for tree placement, excluding
     * nodes in row zero.
     *
     * @return a list of plantable nodes.
     */
    public List<Node> plantableTiles() {
        List<Node> order = Traversals.dfs(this.graph, this.start);
        List<Node> plantable = new ArrayList<>();
        for (Node curr : order) {
            if (curr.isPlantable() && curr.getRow()!=0) plantable.add(curr);
        }
        return plantable;
    }

    /**
     * Checks whether the goal is reachable from the world's start node
     * using safe graph traversal.
     *
     * @return true if the goal is reachable; false otherwise.
     */
    public boolean validGrid() {
        return goalConnected(this.start);
    }

    /**
     * Checks whether the goal node is present in the specified traversal order.
     *
     * @param order the list of nodes visited during a graph traversal.
     * @return true if the list contains the goal node; false otherwise.
     */
    private boolean containsGoal(List<Node> order) {
        for (Node node : order) {
            if (node.isGoal()) return true;
        }
        return false;
    }

    /**
     * Calculates the least-cost path from the specified starting node to the goal
     * using Dijkstra's algorithm and safe traversal.
     *
     * @param start the node from which the pathfinding begins.
     * @return an entry containing the calculated path and its associated cost.
     */
    public Map.Entry<List<Node>, Integer> getSafestPath(Node start) {
        return Traversals.dijkstra(this.graph, start, node -> node.isGoal(), Traversals.trackSafely);
    }
    
    /**
     * Moves the player one column to the right if the destination exists
     * and is not blocked by a tree. Increments the turn counter after
     * a successful movement.
     */
    private void moveRight() {
        if (graph.hasNode(this.player.getRow(), this.player.getCol() + 1) && !(graph.getNodeAtPosition(this.player.getRow(), this.player.getCol() + 1).isBlocked())) {
            this.player.setCol(this.player.getCol() + 1);
            this.turnCounter += 1;
        }
    }   

    /**
     * Moves the player one column to the left if the destination exists
     * and is not blocked by a tree. Increments the turn counter after
     * a successful movement.
     */
    private void moveLeft() {
        if (graph.hasNode(this.player.getRow(), this.player.getCol() - 1) && !(graph.getNodeAtPosition(this.player.getRow(), this.player.getCol() - 1).isBlocked())) {
            this.player.setCol(this.player.getCol() - 1);
            this.turnCounter += 1;
        }
    }

    /**
     * Moves the player one row up if the destination exists
     * and is not blocked by a tree. Increments the turn counter after
     * a successful movement.
     */
    private void moveUp() {
        if (graph.hasNode(this.player.getRow() + 1, this.player.getCol()) && !(graph.getNodeAtPosition(this.player.getRow() + 1, this.player.getCol()).isBlocked())) {
            this.player.setRow(this.player.getRow() + 1);
            this.turnCounter += 1;
        }
    }

    /**
     * Moves the player one row down if the destination exists
     * and is not blocked by a tree. Increments the turn counter after
     * a successful movement.
     */
    private void moveDown() {
        if (graph.hasNode(this.player.getRow() - 1, this.player.getCol()) && !(graph.getNodeAtPosition(this.player.getRow() - 1, this.player.getCol()).isBlocked())) {
            this.player.setRow(this.player.getRow() - 1);
            this.turnCounter += 1;

        }
    }

    /**
     * Checks the player's current position for victory, death, or a collectible
     * coin. Reaching the goal triggers victory, while entering a deadly node
     * kills the player and resets their coin count. Collects a coin if one is
     * present at the player's position.
     */
    public void checkPlayerPosition() {
        Node node = this.getPlayerPosition();
        if (node.isGoal()) {
            this.victory = true;
        } else if (node.isDeadly()) {
            this.player.setAlive(false);
            this.player.resetCoins();
        }
        if(node.hasCoin()){
            node.setHasCoin(false);
            this.getPlayer().addCoin();
        }
    }

    /**
     * Returns the node currently occupied by the player.
     *
     * @return the node at the player's current row and column.
     */
    public Node getPlayerPosition() {
        return graph.getNodeAtPosition(this.player.getRow(), this.player.getCol());
    }

    /**
     * Checks whether the player is currently standing on a river tile.
     *
     * @return true if the player's current node is a river tile; false otherwise.
     */
    public boolean isPlayerOnRiver(){
        return getPlayerPosition().getTileType().equals(Node.TileType.RIVER);
    }

    /**
     * Returns the Player object associated with this world.
     *
     * @return the world's player.
     */
    public Player getPlayer(){
        return this.player;
    }

    /**
     * Returns the number of successful player movements made during the game.
     *
     * @return the current turn count.
     */
    public int getTurnCounter(){
        return this.turnCounter;
    }

    /**
     * Returns whether the player has reached the goal.
     *
     * @return true if victory has been achieved; false otherwise.
     */
    public boolean getVictory(){
        return this.victory;
    }

    /**
     * Sets the world's victory status.
     *
     * @param bool the new victory status.
     */
    public void setVictory(boolean bool) {
        this.victory = bool;
    }

    /**
     * Checks whether the game has ended because the player has died.
     *
     * @return true if the player is dead; false otherwise.
     */
    public boolean isGameOver() {
        return !this.player.getAlive();
    }

    /**
     * Sets the number of turns completed in the game.
     *
     * @param turns the new turn count.
     */
    public void setTurnCounter(int turns) {
        this.turnCounter = turns;
    }

    /**
     * Returns the current game status based on the player's living status
     * and whether victory has been achieved.
     *
     * @return VICTORY if the player has won, DEAD if the player has died,
     * or PLAYING otherwise.
     */
    public Status getGameStatus() {
        if (this.getVictory()) return Status.VICTORY;
        if (this.isGameOver()) return Status.DEAD;
        return Status.PLAYING;
    }

    /**
     * Resets the world if the game has ended through death or victory.
     * Does nothing if the game is still being played.
     *
     * @return true if the world was reset; false if the game was still active.
     */
    public boolean reset() {
        if (!this.isGameOver() && !this.getVictory()) {
            return false;
        }
        this.worldReset();
        return true;
    }

    /**
     * Resets the player's position to the start node, restores the player's
     * living status, clears the victory status, and resets the turn counter.
     */
    public void worldReset() {
        this.setPlayer();
        this.player.setAlive(true);
        this.setVictory(false);
        this.setTurnCounter(0);
        this.getPlayer().resetCoins();
    }

    /**
     * Moves every car on the graph one column in its row's designated direction.
     * Cars in even-numbered rows move right, while cars in odd-numbered rows
     * move left. Cars wrap around to the opposite side of the row when reaching
     * its boundary.
     */
    public void moveCars(){
        List<Node> cars = new ArrayList<>();

        //find and store every node with a car on it, then clear the car
        for(Node node : this.getGraph().getNodes()){
            if(node.getTileObject().equals(Node.TileObject.CAR)){
                cars.add(node);
                this.getGraph().clearTileObject(node.getRow(), node.getCol());
            }
        }

        //move every car in the row one tile in the row's direction
        int row; int col; int direction; int newCol;
        for(Node node : cars){
            row = node.getRow(); col = node.getCol();

            // even rows move right, odd rows move left
            direction = (row%2 == 0) ? 1 : -1;

            newCol = Math.floorMod(col+direction, numCols);

            this.getGraph().placeCar(row, newCol);
        }
    }

    /**
     * Moves every log on the graph one column in its row's designated direction.
     * Logs in even-numbered rows move right, while logs in odd-numbered rows
     * move left. Logs wrap around to the opposite side of the row when reaching
     * its boundary. Coins on logs are preserved during movement.
     *
     * If carryPlayer is true and the player is standing on a log, the player
     * is moved along with that log.
     *
     * @param carryPlayer whether the player should be carried when standing
     * on a moving log.
     */
    public void moveLogs(boolean carryPlayer){
        Node playerPosition = getPlayerPosition();
        boolean playerOnLog = playerPosition.getTileObject().equals(Node.TileObject.LOG);
        int playerRow = playerPosition.getRow();
        int playerCol = playerPosition.getCol();
        int newPlayerCol;
        List<Node> logs = new ArrayList<>();
        List<Boolean> logCoins = new ArrayList<>();
        for(Node node : this.getGraph().getNodes()){
            if(node.getTileObject().equals(Node.TileObject.LOG)){
                logs.add(node);
                logCoins.add(node.hasCoin());
                this.getGraph().clearTileObject(node.getRow(), node.getCol());
                node.setHasCoin(false);
            }
        }
        int row; int col; int direction; int newCol;
        for(int i=0; i<logs.size(); i++){
            Node node = logs.get(i);
            row = node.getRow(); col = node.getCol();
            direction = (node.getRow() % 2 == 0) ? 1 :-1;
            newCol = Math.floorMod(col+direction, numCols);
            this.getGraph().placeLog(row, newCol);
            this.getGraph().getNodeAtPosition(row, newCol).setHasCoin(logCoins.get(i));
        }

        if(playerOnLog && carryPlayer){
            direction = (playerRow % 2 == 0) ? 1 :-1;
            newPlayerCol = Math.floorMod(playerCol + direction, numCols);

            this.getPlayer().setCol(newPlayerCol);
        }
    }
}