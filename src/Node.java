import java.util.Set;
import java.util.Collections;
import java.util.EnumSet;

/**
 * Node class
 * 
 * The vertex of our graph, stores row and column coordinates, a weight/cost, what tile type
 * the node is, and what tile object is on the vertex.
 * 
 * @author Gabe Nathe
 * @version 1.0
 */

public class Node {

    private final TileType tileType;
    private final int row;
    private final int col;
    private int cost;
    private TileObject tileObject;
    public static final int DEATH_COST = 1000;
    private boolean hasCoin;

    /**
     * TileType enum class
     * 
     * An enum class that has the types of tiles in our game. Stores a cost, the danger associated
     * with that type of tile.
     */
    enum TileType {
        GRASS(1), ROAD(2), RIVER(DEATH_COST), GOAL(1), START(1);

        private final int cost;

        /**
         * Constructor for the TileType enum class.
         * @param cost the weight/danger associated with that type of tile.
         */
        TileType(int cost) {
            this.cost = cost;
        }

        /**
         * Getter method for the cost of a tile type.
         * @return an integer, the cost of the tile type.
         */
        public int getCost() {
            return this.cost;
        }
    }

    /**
     * TileObject enum class
     * 
     * An enum class that has the types of objects that will be placed on tiles in our game. Stores
     * a cost associated with the danger of the object and a set of tileTypes that the object can
     * be placed on.
     */
    enum TileObject {
        CAR(EnumSet.of(TileType.ROAD), DEATH_COST),
        LOG(EnumSet.of(TileType.RIVER), 1),
        TREE(EnumSet.of(TileType.GRASS), 1),
        LILYPAD(EnumSet.of(TileType.RIVER), 1),
        NONE(EnumSet.allOf(TileType.class), 1);

        private final Set<TileType> allowedTiles;
        private final int cost;

        /**
         * Constructor for TileObjects.
         * @param allowedTiles a set of tile types that the object can be placed on.
         * @param cost the weight/danger associated with the object.
         */
        TileObject(Set<TileType> allowedTiles, int cost) {
            this.allowedTiles = allowedTiles;
            this.cost = cost;
        }

        /**
         * Getter method for a tile object's tiles that it is allowed to be on
         * @return an unmodifiable set of those allowed tiles
         */
        public Set<TileType> getAllowedTiles() { 
            return Collections.unmodifiableSet(allowedTiles); 
        }

        /**
         * Getter method for the cost of a tile object
         * @return an integer value representing the cost
         */
        public int getCost() { 
            return cost; 
        }

        /**
         * Checks if a tile object can be on a specified tile type
         * @param type the tile type we want to check if the tile object can be on
         * @return a boolean, true or false if the object is compatible with that tile or not
         */
        public boolean canBeOn(TileType type) {
            return getAllowedTiles().contains(type);
        }
    }

    /**
     * Constructor for the Node class
     * @param tileType the type of tile that the node is
     * @param row the node's row coordinate
     * @param col the node's column coordinate
     * @param tileObject the tile object that will be placed on the node
     * @throws NullPointerException if either the tileType or the tileObject is null
     * @throws IllegalArgumentException if either the row or column coordinate is negative
     */
    public Node(TileType tileType, int row, int col, TileObject tileObject) {
        if(tileType == null || tileObject == null){
            throw new NullPointerException("Neither TileType or TileObject can be null");
        }
        if(row < 0 || col < 0){
            throw new IllegalArgumentException("Coordinates cannot be negative.");
        }
        this.tileType = tileType;
        this.row = row;
        this.col = col;

        // if the tile object is compatible with the tile, then keep it. Otherwise set to NONE
        if (tileObject.canBeOn(tileType)) {
            this.tileObject = tileObject;
        } else{
            this.tileObject = TileObject.NONE;
        }
        // if the tile object is NONE, retain the tile type's cost. Otherwise set as cost of the object
        if(this.tileObject == TileObject.NONE){
            this.cost = tileType.getCost();
        } else{
            this.cost = this.tileObject.getCost();
        }
    }

    /**
     * Getter method for a node's tile type.
     * @return a tileType object, the tile type of the node.
     */
    public TileType getTileType() {
        return this.tileType;
    }

    /**
     * Getter method for the row coordinate of a node.
     * @return an integer, the row coordinate of the node.
     */
    public int getRow() {
        return this.row;
    }

    /**
     * Getter method for the column coordinate of a node.
     * @return an integer, the column coordinate of the node.
     */
    public int getCol() {
        return this.col;
    }

    /**
     * Getter method for the cost of a node.
     * @return an integer, the cost of the node.
     */
    public int getCost() {
        return this.cost;
    }

    /**
     * Getter method for the object placed on a node.
     * @return a tileObject object, the object on the node
     */
    public TileObject getTileObject() {
        return this.tileObject;
    }

    /**
     * Getter method for the ID of a node, which is an ordered pair of it's row and column coordinates.
     * @return a string, formatted as row,col (i.e. 1,1).
     */
    public String getID() {
        return row + "," + col;
    }

    public boolean hasCoin(){
        return this.hasCoin;
    }

    /**
     * Setter method for the cost of a node.
     * @param cost an integer, the weight/danger to be assigned to the node.
     */
    private void setCost(int cost) {
        this.cost = cost;
    }

    /**
     * Setter method for the object to be placed on a node.
     * @param tileObject a TileObject object, the object to be placed on the node.
     * @return a boolean, whether or not the specified object was successfully placed.
     */
    public boolean setTileObject(TileObject tileObject) {
        boolean didObjectChange = false;
        // If the object can be on the tile, keep it. Otherwise do nothing
        if(tileObject.canBeOn(this.tileType)){
            this.tileObject = tileObject;
            didObjectChange = true;
        }
        // If the object is NONE, set cost to tile type's. Otherwise set to cost of object
        if(this.tileObject == TileObject.NONE){
            setCost(this.tileType.getCost());
        } else{
            setCost(this.tileObject.getCost());
        }
        return didObjectChange;
    }

    /**    (non-Javadoc)
     * Compares the ID of two nodes (their location). Nodes are equal if they have the same location.
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Node)) {
            return false;
        }
        return this.getID().equals((((Node) o).getID()));
    }

    /**    (non-Javadoc)
     * Returns the hashcode of the ID of the node.
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return this.getID().hashCode();
    }

    /**
     * Checks if a node's cost is DEATH_COST (and is therefore deadly/will kill the player).
     * @return a boolean, if the node is deadly.
     */
    public boolean isDeadly(){
        return this.cost == DEATH_COST;
    }

    /**
     * Checks if a node has a tree on it (and therefore has no edges leading to it and cannot be
     * traveled to).
     * @return a boolean, whether or not the node's tile object is a tree.
     */
    public boolean isBlocked(){
        return this.getTileObject().equals(Node.TileObject.TREE);
    }

    /**
     * Checks if a node is the goal (is of tile type GOAL).
     * @return a boolean, whether or not a node is of tile type goal.
     */
    public boolean isGoal() {
        return this.getTileType().equals(Node.TileType.GOAL);
    }

    /**
     * Checks if a node can have a tree planted on it (if it is an empty grass tile).
     * @return a boolean, whether or not the node is a grass tile with NONE object.
     */
    public boolean isPlantable() {
        return this.getTileObject().equals(Node.TileObject.NONE) && this.getTileType().equals(Node.TileType.GRASS);
    }

    public void setHasCoin(boolean hasCoin){
        this.hasCoin = hasCoin;
    }
}