public class Edge {
    
    private final String destination;
    private final Node a;
    private final Node b;
    private int weight;

    public Edge(Node a, Node b) {
        if (a == null || b == null) {
            throw new NullPointerException("Node(s) cannot be null.");
        }
        this.a = a;
        this.b = b;
        this.destination = a.getID() + "->" + b.getID();
        this.weight = b.getCost();
    }

    public String getDestination() { 
        return this.destination; 
    }

    public int getWeight() {
        return this.weight;
    }

    public void setWeight(int weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight cannot be less than or equal to zero.");
        }
        this.weight = weight;
    }

    public void updateWeight(Node.TileObject tileObject) {
        this.b.setTileObject(tileObject);
        this.setWeight(b.getCost());
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Edge)) {
            return false;
        }
        return this.destination.equals(((Edge) o).destination);
    }

    @Override
    public int hashCode() {
        return this.destination.hashCode();
    }

}