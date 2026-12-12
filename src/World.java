import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class World {

    private final Graph graph;
    private Node start;
    private Node goal;
    private Player player = new Player();
    private int turnCounter;
    boolean victory = false;

    enum Direction {
        UP, DOWN, LEFT, RIGHT;

        Direction() {}
    }

    enum Status {
        PLAYING, DEAD, VICTORY;

        Status() {}
    }

    public World(Graph graph) {
        this.graph = graph;
        this.setStart();
        this.setGoal();
        this.setPlayer();
        this.turnCounter = 0;
        if (!this.validGrid()) {
            //throw new IllegalArgumentException("Grid is not valid.");
        }
    }

    public Graph getGraph() {
        return this.graph;
    }

    public void setPlayer() {
        player.setRow(start.getRow());
        player.setCol(start.getCol());
    }

    public void setStart() {
        this.start = this.graph.getStart();
    }

    public void setGoal() {
        this.goal = this.graph.getGoal();
    }

    public void movePlayer(Direction dir) {
        if (this.isGameOver() || this.getVictory()) {
            return;
        }

        if (dir == null) {
            throw new NullPointerException("Invalid direction.");
        }
        if (dir.equals(Direction.UP)) moveUp();
        if (dir.equals(Direction.DOWN)) moveDown();
        if (dir.equals(Direction.LEFT)) moveLeft();
        if (dir.equals(Direction.RIGHT)) moveRight();
        this.checkPlayerPosition();
    }    
    public boolean goalConnected(Node node) {
        List<Node> order = Traversals.dfs(this.graph, node, Traversals.trackSafely);
        return this.containsGoal(order);
    }

    public boolean canWin() {
        Node startPosition = null;
        for (Node node : this.graph.getNodes()) {
            if (node.getID().equals(this.player.getID())) {
                startPosition = node;
                break;
            }
        }
        List<Node> order = Traversals.dfs(this.graph, startPosition, Traversals.trackSafely);
        return this.containsGoal(order);
    }

    public boolean trapped(Node node) {
        //List<Node> order = Traversals.dfs(this.graph, node, edge -> !edge.getB().isDeadly());
        //return order.size() == 1;
        return false;
    }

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

    public List<Node> plantableTiles() {
        List<Node> order = Traversals.dfs(this.graph, this.start);
        List<Node> plantable = new ArrayList<>();
        for (Node curr : order) {
            if (curr.isPlantable() && curr.getRow()!=0) plantable.add(curr);
        }
        return plantable;
    }

    public void plantTrees() {
        // where to pick where to plant? random?
        int everyOther = 0;
        for (Node node : this.plantableTiles()) {
            if (everyOther % 2 == 0) {
                this.graph.plantTree(node.getRow(), node.getCol());
            }
            everyOther += 1;
        }
    }

    public boolean validGrid() {
        return goalConnected(this.start);
    }

    private boolean containsGoal(List<Node> order) {
        for (Node node : order) {
            if (node.isGoal()) return true;
        }
        return false;
    }

    public Map.Entry<List<Node>, Integer> getSafestPath(Node start) {
        return Traversals.dijkstra(this.graph, start, node -> node.isGoal(), Traversals.trackSafely);
    }
    
    private void moveRight() {
        if (graph.hasNode(this.player.getRow(), this.player.getCol() + 1) && !(graph.getNodeAtPosition(this.player.getRow(), this.player.getCol() + 1).isBlocked())) {
            this.player.setCol(this.player.getCol() + 1);
            this.turnCounter += 1;
        }
    }   

    private void moveLeft() {
        if (graph.hasNode(this.player.getRow(), this.player.getCol() - 1) && !(graph.getNodeAtPosition(this.player.getRow(), this.player.getCol() - 1).isBlocked())) {
            this.player.setCol(this.player.getCol() - 1);
            this.turnCounter += 1;
        }
    }

    private void moveUp() {
        if (graph.hasNode(this.player.getRow() + 1, this.player.getCol()) && !(graph.getNodeAtPosition(this.player.getRow() + 1, this.player.getCol()).isBlocked())) {
            this.player.setRow(this.player.getRow() + 1);
            this.turnCounter += 1;
        }
    }

    private void moveDown() {
        if (graph.hasNode(this.player.getRow() - 1, this.player.getCol()) && !(graph.getNodeAtPosition(this.player.getRow() - 1, this.player.getCol()).isBlocked())) {
            this.player.setRow(this.player.getRow() - 1);
            this.turnCounter += 1;

        }
    }

    public void checkPlayerPosition() {
        Node node = this.getPlayerPosition();
        if (node.isGoal()) {
            this.victory = true;
        } else if (node.isDeadly()) {
            this.player.setAlive(false);
        }
    }

    public Node getPlayerPosition() {
        return graph.getNodeAtPosition(this.player.getRow(), this.player.getCol());
    }

    public Player getPlayer(){
        return this.player;
    }

    public int getTurnCounter(){
        return this.turnCounter;
    }

    public boolean getVictory(){
        return this.victory;
    }

    public void setVictory(boolean bool) {
        this.victory = bool;
    }

    public boolean isGameOver() {
        return !this.player.getAlive();
    }

    public void setTurnCounter(int turns) {
        this.turnCounter = turns;
    }

    public Status getGameStatus() {
        if (this.getVictory()) return Status.VICTORY;
        if (this.isGameOver()) return Status.DEAD;
        return Status.PLAYING;
    }

    public boolean reset() {
        if (!this.isGameOver() && !this.getVictory()) {
            return false;
        }
        this.setPlayer();
        this.player.setAlive(true);
        this.setVictory(false);
        this.setTurnCounter(0);
        return true;
    }
}