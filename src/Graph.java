import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

/**
 * Graph class, creates the graph, or the grid, of the game which contains
 * nodes and will be traversed by the player. Stores an adjacencyMap containing keys of Nodes
 * and values of that nodes set of edges, and a positionMap containing key keys of string locations 
 * on the grid and values of the node at that location (if there is one).
 * 
 * @author Gabe Nathe
 * @version 1.0
 */
public class Graph {

    private Map<Node, Set<Edge>> adjacencyMap;
    private Map<String, Node> positionMap;

    /**
     * Constructor for the Graph class, creates a Graph object. Initializes its two maps.
     */
    public Graph() {
        this.adjacencyMap = new HashMap<>();
        this.positionMap = new HashMap<>();
    }

    /**
     * Getter method for the positionMap of the graph, pairing a coordinate position to a node.
     * @return a hash map, a copy of the positionMap of the graph.
     */
    public Map<String, Node> getPositionMap(){
        return new HashMap<String, Node>(positionMap);
    }

    /**
     * Determines the number of columns in the graph by checking each node for the maximum column value.
     * @return an integer, the number of columns in the graph.
     */
    public int getNumCols(){
        int maxCol = -1;

        for(Node node : this.getNodes()){
            maxCol = Math.max(maxCol, node.getCol());
        }
        return maxCol+1;
    }

    /**
     * Checks if a specified node exists in the graph's map.
     * @param node a Node object, the object to be checked.
     * @throws IllegalArgumentException if the node cannot be found in the map
     */
    private void checkNode(Node node){
        if(!hasNode(node)){
            throw new IllegalArgumentException("Node is not in the map.");
        }
    }

    /**
     * Getter method for the size of the graph.
     * @return an integer, the number of nodes in the graph (the size of the adjacencyMap's keyset).
     */
    public int getSize(){
        return adjacencyMap.keySet().size();
    }

    /**
     * Getter method for the cost of a node, accessed from the graph.
     * @param node the Node object that we want the cost of.
     * @return returns the cost of the node using node's helper method (@see Node#getCost()).
     */
    public int getNodeCost(Node node){
        checkNode(node);
        return node.getCost();
    }

    /**
     * Getter method for all the nodes in the graph.
     * @return an unmodifiable set of the node keys from the graph's adjacencyMap.
     */
    public Set<Node> getNodes(){
        return Collections.unmodifiableSet(adjacencyMap.keySet());
    }

    /**
     * Getter method to find a node at a specific grid location.
     * @param row an integer, the row coordinate we want to search at
     * @param col an integer, the column coordinate we want to search at.
     * @return a Node object, if one exists at that location.
     * @throws IllegalArgumentException if the row or column coordinates are negative or if their is
     * no node at the position of the graph.
     */
    public Node getNodeAtPosition(int row, int col){
        if(row < 0 || col < 0){
            throw new IllegalArgumentException("Node coordinates cannot be negative.");
        }
        Node node = positionMap.get(row+","+col);
        if(node == null){
            throw new IllegalArgumentException("No node at specified position.");
        }
        return node;
    }

    /**
     * Getter method for the neighbors of a node (all nodes reachable from a node).
     * @param node the Node object whose neighbors are desired.
     * @return a set of Node objects, those that are the neighbors of the parameter node.
     * @throws IllegalArgumentException if the specified node is not in the graph.
     */
    public Set<Node> getNeighbors(Node node){
        Set<Node> neighbors = new HashSet<>();
        for(Edge edge : getEdges(node)){
            neighbors.add(edge.getB());
        }
        return neighbors;
    }

    /**
     * Getter method for the edges of a particular node.
     * @param node the Node object whose edges are desired.
     * @return an unmodifiable set of the edges of the node, taken from the graph's adjacencyMap.
     */
    public Set<Edge> getEdges(Node node){
        checkNode(node);
        return Collections.unmodifiableSet(adjacencyMap.get(node));
    }

    /**
     * Returns the directed edge from node a to node b.
     * @param a the starting node of the desired edge.
     * @param b the destination node of the desired edge.
     * @return the edge from a to b.
     * @throws IllegalArgumentException if either node is not in the graph or no edge exists from a to b.
     */
    public Edge getEdge(Node a, Node b){
        checkNode(a);
        checkNode(b);
        Set<Edge> edges = adjacencyMap.get(a);
        for(Edge edge : edges){
            if(edge.getDestination().equals(a.getID()+"->"+b.getID())){
                return edge;
            }
        }
        throw new IllegalArgumentException("No edge exists between these nodes.");
    }

    /**
     * Adds an edge (two edges, one each way) between two specified nodes.
     * @param a a Node object, will be connected to another node with an edge and have another 
     * node connect to it as well.
     * @param b a Node object, will be connected to node the other node passed in.
     * @return a boolean, true if both directed edges were added; false otherwise.
     * @throws IllegalArgumentException if the same node gets passed twice (Cannot create an edge).
     */
    public boolean addEdge(Node a, Node b) {
        checkNode(a);
        checkNode(b);
        if(a.equals(b)){
            throw new IllegalArgumentException("Cannot create edge from a node to itself.");
        }
        boolean added1 = adjacencyMap.get(a).add(new Edge(a, b)); 
        boolean added2 = adjacencyMap.get(b).add(new Edge(b, a));
        return added1 && added2;
    }

    /**
     * Removes the edge from a to b and from b to a. 
     * @param a a Node object, from which an edge to b will be removed.
     * @param b a Node object, from which an edge to a will be removed.
     * @return a boolean, true if both edges were successfully removed; false otherwise.
     */
    public boolean removeEdge(Node a, Node b){
        checkNode(a);
        checkNode(b);
        boolean removed1 = adjacencyMap.get(a).remove(new Edge(a, b));
        boolean removed2 = adjacencyMap.get(b).remove(new Edge(b, a));
        return removed1 && removed2;
    }

    /**
     * Removes all the edges pointing to and from a specific node.
     * @param a a Node object, the node from which all edges to and from will be removed.
     */
    public void removeAllEdges(Node a){
        checkNode(a);
        for(Edge edge : new HashSet<>(getEdges(a))){
            removeEdge(a, edge.getB());
        }
    }

    /**
     * Attempts to place a new tile object onto a node and updates its
     * stored cost accordingly.
     * @param b the node whose tile object is to be changed.
     * @param tileObject the new tile object to place on node b.
     * @return true if the tile object was successfully changed; false otherwise.
     * @throws NullPointerException if tileObject is null.
     * @see Node#setTileObject(Node.TileObject)
     */
    public boolean updateWeight(Node b, Node.TileObject tileObject){
        checkNode(b);
        if(tileObject == null){
            throw new NullPointerException("Tile Object cannot be null.");
        }
        return b.setTileObject(tileObject);
    }

    /**
     * Checks whether edges exist both ways between two specified nodes.
     * @param a a Node object, which will be checked for an edge to node b.
     * @param b a Node object, which will be checked for an edge to node a.
     * @return a boolean, whether or not the two nodes have edges going both ways between them.
     */
    public boolean hasEdge(Node a, Node b){
        if(!hasNode(a) || !hasNode(b)){
            return false;
        }
        return adjacencyMap.get(a).contains(new Edge(a, b)) && adjacencyMap.get(b).contains(new Edge(b, a));
    }

    /**
     * Adds a node to the graph in adjacencyMap and records its location in positionMap.
     * @param node the Node object to be added to the graph.
     * @return a boolean, whether or not the node was successfully added.
     * @throws NullPointerException if the node passed is null.
     * @throws IllegalArgumentException if that node already exists in the graph.
     */
    public boolean addNode(Node node){
        if(node == null){
            throw new NullPointerException("Node cannot be null.");
        }
        if(hasNode(node)){
            throw new IllegalArgumentException("Cannot add node that already exists.");
        }
        adjacencyMap.put(node, new HashSet<Edge>());
        positionMap.put(node.getID(), node);
        return true;
    }

    /**
     * Checks whether a certain Node object exists in the graph by checking for its key in the adjacencyMap.
     * @param node a Node object, the one you are looking for.
     * @return a boolean, whether or not the specified node exists.
     * @throws NullPointerException if the node passed is null.
     */
    public boolean hasNode(Node node){
        if(node == null){
            throw new NullPointerException("Node cannot be null.");
        }
        return adjacencyMap.containsKey(node);
    }

    /**
     * Checks if the graph has a node at a specified position. Negative coordinates return false rather
     * than throwing an exception.
     * @param row an integer, the row coordinate to be checked
     * @param col an integer, the column coordinate to be checked.
     * @return a boolean, whether or not the graph has a node at that location (checked by positionMap).
     */
    public boolean hasNode(int row, int col) {
        String id = row + "," + col;
        return positionMap.containsKey(id);
    }

    /**
     * Removes a node from the graph and deletes all edges pointing to and from it.
     * @param node the node to be removed from the graph.
     * @return a boolean, whether or not a node was successfully removed from the graph.
     */
    public boolean removeNode(Node node){
        checkNode(node);
        Set<Edge> edges = new HashSet<>(getEdges(node));
        for(Edge edge : edges){
            removeEdge(node, edge.getB());
        }
        adjacencyMap.remove(node);
        positionMap.remove(node.getID());
        return !hasNode(node);
    }

    /**
     * Places a tree object on the vertex at a specified location and removes all edges pointing to
     * and from the node.
     * @param row an integer, the row coordinate of the vertex to be planted.
     * @param col an integer, the column coordinate of the vertex to be planted.
     * @throws IllegalArgumentException if the specified coordinate is not a grass tile.
     */
    public void plantTree(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.GRASS)){
            updateWeight(node, Node.TileObject.TREE);
            removeAllEdges(node);
            return;
        }
        throw new IllegalArgumentException("Cannot plant tree on a non-grass tile.");
    }

    /**
     * Places a car object on the vertex at a specified location.
     * @param row an integer, the row coordinate of the vertex to be placed.
     * @param col an integer, the column coordinate of the vertex to be placed.
     * @throws IllegalArgumentException if the specified tile is not a road tile.
     */
    public void placeCar(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.ROAD)){
            updateWeight(node, Node.TileObject.CAR);
            return;
        }
        throw new IllegalArgumentException("Cannot place car on a non-road tile.");
    }

    /**
     * Places a log object on the vertex at a specified location.
     * @param row an integer, the row coordinate of the vertex to be placed.
     * @param col an integer, the column coordinate of the vertex to be placed.
     * @throws IllegalArgumentException if the specified vertex is not a river tile.
     */
    public void placeLog(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.RIVER)){
            updateWeight(node, Node.TileObject.LOG);
            return;
        }
        throw new IllegalArgumentException("Cannot place log on a non-river tile.");
    }

    /**
     * Places a lilypad object on the vertex at a specified location.
     * @param row an integer, the row coordinate of the vertex to be placed.
     * @param col an integer, the column coordinate of the vertex to be placed.
     * @throws IllegalArgumentException if the specified vertex is not a river tile.
     */
    public void placeLilypad(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.RIVER)){
            updateWeight(node, Node.TileObject.LILYPAD);
            return;
        }
        throw new IllegalArgumentException("Cannot place lilypad on a non-river tile.");
    }

    /**
     * Clears a specified vertex location of any tile objects that may be on it, leaving it with NONE.
     * @param row an integer, the row coordinate of the vertex to be cleared.
     * @param col an integer, the column coordinate of the vertex to be cleared.
     */
    public void clearTileObject(int row, int col){
        updateWeight(getNodeAtPosition(row, col), Node.TileObject.NONE);
        return;
    }

    /**
     * Gets the total number vertices with tree objects in the graph.
     * @return an integer, the number of vertices in the graph with tree objects.
     */
    public int getTotalTrees() {
        int trees = 0;
        for (Node node : this.adjacencyMap.keySet()) {
            if (node.getTileObject().equals(Node.TileObject.TREE)) trees += 1;
        }
        return trees;
    }

    /**
     * Finds and returns the start node of the graph (since there is only one).
     * @return a Node object, the start node of the graph. Null if no start is found.
     */
    public Node getStart() {
        for (Node node : this.adjacencyMap.keySet()) {
            if (node.getTileType().equals(Node.TileType.START)) return node;
        }
        return null;
    }

    /**
     * Finds and returns the goal node of the graph (since there is only one).
     * @return a Node object, the goal node of the graph. Null if no goal is found.
     */
    public Node getGoal() {
        for (Node node : this.adjacencyMap.keySet()) {
            if (node.getTileType().equals(Node.TileType.GOAL)) return node;
        }
        return null;
    }
}