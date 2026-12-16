import java.util.Set;
import java.util.Collections;
import java.util.EnumSet;

/**
 * Represents a vertex in the game graph. Each Node stores its grid coordinates,
 * underlying tile type, occupying tile object, and associated movement cost.
 * Nodes can also track whether they contain a collectible coin.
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
    * Represents the underlying types of tiles in the game. Each tile type
    * defines a default movement cost that is used when no object occupies it.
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
     * Represents objects that can occupy game tiles. Each object defines
     * the tile types on which it can appear and its associated movement cost.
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
    * Returns the unique identifier of this node, formatted as "row,col".
    *
    * @return a string representing the node's grid coordinates.
    */
    public String getID() {
        return row + "," + col;
    }

    /**
     * Getter method for whether or not the node has a coin on it.
     * @return a boolean, true if the node has a coin, false if it doesn't.
     */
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
     * Attempts to place a tile object on this node. If the object is compatible
     * with the node's tile type, it replaces the current object. The node's cost
     * is then updated accordingly.
     *
     * @param tileObject the object to place on the node.
     * @return true if the object was successfully placed; false otherwise.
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

    /**
     * Compares this node with another object. Two nodes are considered equal
     * if they have the same grid coordinates.
     *
     * @param o the object to compare with this node.
     * @return true if the objects represent the same node; false otherwise.
     * @see #hashCode()
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Node)) {
            return false;
        }
        return this.getID().equals((((Node) o).getID()));
    }

    /**
     * Returns a hash code based on this node's grid coordinates.
     *
     * @return the hash code of this node.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return this.getID().hashCode();
    }

    /**
     * Determines whether this node has a deadly movement cost.
     *
     * @return true if the node's cost equals DEATH_COST; false otherwise.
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

    /**
     * Setter method for the coin status of a node.
     * @param hasCoin a boolean, true if placing a coin on the node, false if taking one off.
     */
    public void setHasCoin(boolean hasCoin){
        this.hasCoin = hasCoin;
    }
}