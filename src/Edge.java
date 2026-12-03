public class Edge {
    
    private final String destination;
    private final Node a;
    private final Node b;

    public Edge(Node a, Node b) {
        if (a == null || b == null) {
            throw new NullPointerException("Node(s) cannot be null.");
        }
        if (a.equals(b)) {
            throw new IllegalArgumentException("Node cannot be adjaecent to itself.");
        }
        this.a = a;
        this.b = b;
        this.destination = a.getID() + "->" + b.getID();
    }

    public Node getA() {
        return this.a;
    }

    public Node getB() {
        return this.b;
    }
    public String getDestination() { 
        return this.destination; 
    }

    public int getWeight() {
        return this.b.getCost();
    }

    public boolean updateWeight(Node.TileObject tileObject) {
        return this.b.setTileObject(tileObject);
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