import java.util.Set;
import java.util.Collections;
import java.util.EnumSet;

public class Node {

    private final TileType tileType;
    private final int row;
    private final int col;
    private int cost;
    private TileObject tileObject;
    public static final int DEATH_COST = 1000;

    enum TileType {
        GRASS(1), ROAD(2), RIVER(DEATH_COST), GOAL(1), START(1);

        private final int cost;

        TileType(int cost) {
            this.cost = cost;
        }

        public int getCost() {
            return this.cost;
        }
    }
    enum TileObject {
        CAR(EnumSet.of(TileType.ROAD), DEATH_COST),
        LOG(EnumSet.of(TileType.RIVER), 1),
        TREE(EnumSet.of(TileType.GRASS), 1),
        LILYPAD(EnumSet.of(TileType.RIVER), 1),
        NONE(EnumSet.allOf(TileType.class), 1);

        private final Set<TileType> allowedTiles;
        private final int cost;

        TileObject(Set<TileType> allowedTiles, int cost) {
            this.allowedTiles = allowedTiles;
            this.cost = cost;
        }

        public Set<TileType> getAllowedTiles() { 
            return Collections.unmodifiableSet(allowedTiles); 
        }

        public int getCost() { 
            return cost; 
        }

        public boolean canBeOn(TileType type) {
            return getAllowedTiles().contains(type);
        }
    }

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

    public TileType getTileType() {
        return this.tileType;
    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public int getCost() {
        return this.cost;
    }

    public TileObject getTileObject() {
        return this.tileObject;
    }

    public String getID() {
        return row + "," + col;
    }

    private void setCost(int cost) {
        this.cost = cost;
    }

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

    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Node)) {
            return false;
        }
        return this.getID().equals((((Node) o).getID()));
    }

    @Override
    public int hashCode() {
        return this.getID().hashCode();
    }

    public boolean isDeadly(){
        return this.cost == DEATH_COST;
    }

    public boolean isBlocked(){
        return this.getTileObject().equals(Node.TileObject.TREE);
    }

    public boolean isGoal() {
        return this.getTileType().equals(Node.TileType.GOAL);
    }

    public boolean isPlantable() {
        return this.getTileObject().equals(Node.TileObject.NONE) && this.getTileType().equals(Node.TileType.GRASS);
    }
}