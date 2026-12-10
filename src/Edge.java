/**
 * Represents an edge in the graph, connecting two nodes. 
 * Edges have a weight and a destination.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */

public class Edge {
    
    /** The destination node of the edge. */
    private final String destination;

    /** The first node of the edge. */
    private final Node a;

    /** The second node of the edge. */
    private final Node b;

    /**
     * Initializes a new edge between two nodes. 
     * 
     * @param a the first node
     * @param b the destination node 
     * @throws NullPointerException if either node is null
     * @throws IllegalArgumentException if the nodes are the same
     */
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

    /**
     * Returns the first node of the edge.
     * 
     * @return the first node
     */
    public Node getA() {
        return this.a;
    }

    /**
     * Returns the second node of the edge.
     * 
     * @return the second node
     */
    public Node getB() {
        return this.b;
    }

    /**
     * Returns the destination string of the edge represented by the IDs of its nodes.
     * 
     * @return the destination string
     */
    public String getDestination() { 
        return this.destination; 
    }

    /**
     * Returns the weight of the edge. 
     * 
     * @return the weight, represented as the cost of the destination node.
     */
    public int getWeight() {
        return this.b.getCost();
    }

    /**
     * Updates the weight of the edge by adding a tile object onto the destination node.
     * 
     * @param tileObject the tile object to set
     * @return true if the weight was updated, false otherwise
     */
    public boolean updateWeight(Node.TileObject tileObject) {
        return this.b.setTileObject(tileObject);
    }

    /**
     * Checks if this edge is equal to another object. 
     * 
     * @param o the object to compare
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Edge)) {
            return false;
        }
        return this.destination.equals(((Edge) o).destination);
    }

    /**
     * Returns the hash code of the edge.
     * 
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return this.destination.hashCode();
    }

}