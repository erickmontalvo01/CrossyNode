import java.util.Set;
import java.util.EnumSet;

public class Node {

    private final TileType tileType;
    private final int row;
    private final int col;
    private int cost;
    private TileObject tileObject;
    private static final int DEATH_COST = 1000;

    enum TileType {
        GRASS(1), ROAD(2), RIVER(DEATH_COST), GOAL(1), START(1);

        private int cost;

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
            return allowedTiles; 
        }
        public int getCost() { 
            return cost; 
        }

        public boolean canBeOn(TileType type) {
            return allowedTiles.contains(type);
        }
    }

    public Node(TileType tileType, int row, int col, TileObject tileObject) {
        this.tileType = tileType;
        this.row = row;
        this.col = col;
        if (tileObject.canBeOn(tileType)) {
            if(tileObject == TileObject.NONE){
                this.cost = tileType.getCost();
            }
            this.cost = tileObject.getCost();
        }
        this.tileObject = tileObject;
    }

    public TileType getType() {
        return this.tileType;
    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public int getCost() {
        return this.tileType.getCost();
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

    public void setTileObject(TileObject tileObject) {
        this.tileObject = tileObject;
        if(tileObject == TileObject.NONE){
            setCost(tileType.getCost());
        }
        setCost(tileObject.getCost());
    }

    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Node)) {
            return false;
        }
        return this.getID() == (((Node) o).getID());
    }

    @Override
    public int hashCode() {
        return this.getID().hashCode();
    }
}