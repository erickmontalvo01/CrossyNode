public class Node {

    private final String type;
    private final int row;
    private final int col;
    private int cost;
    private boolean hasCar;
    private boolean hasLog;
    private boolean hasTree;
    private boolean hasLilyPad;

    Node(String type, int row, int col, int cost, boolean hasCar, boolean hasLog, boolean hasTree, boolean hasLilyPad) {
        if (cost <= 0) {
            throw new IllegalArgumentException("Cost cannot be less than or equal to zero.");
        }
        this.type = type;
        this.row = row;
        this.col = col;
        this.cost = cost; 
        this.hasCar = hasCar;
        this.hasLog = hasLog;
        this.hasTree = hasTree;
        this.hasLilyPad = hasLilyPad;
    }

    public String getType() {
        return this.type;
    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public boolean getHasCar() {
        return this.hasCar;
    }

    public boolean getHasLog() {
        return this.hasLog;
    }

    public boolean getHasTree() {
        return this.hasTree;
    }

    public boolean getHasLilyPad() {
        return this.hasLilyPad;
    }

    public int getCost() {
        return this.getCost();
    }

    public String getID() {
        return row + "," + col;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public void setHasCar(boolean hasCar) {
        this.hasCar = hasCar;
    }

    public boolean setHasLog(boolean hasLog) {
        return this.hasLog = hasLog;
    }

    public boolean setHasTree(boolean hasTree) {
        return this.hasTree = hasTree;
    }

    public boolean setHasLilyPad(boolean hasLilyPad) {
        return this.hasLilyPad = hasLilyPad;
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