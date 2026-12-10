import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

public class Graph {

    private Map<Node, Set<Edge>> adjacencyMap;
    private Map<String, Node> positionMap;

    public Graph() {
        this.adjacencyMap = new HashMap<>();
        this.positionMap = new HashMap<>();
    }

    private void checkNode(Node node){
        if(!hasNode(node)){
            throw new IllegalArgumentException("Node is not in the map.");
        }
    }

    public int getSize(){
        return adjacencyMap.keySet().size();
    }

    public int getNodeCost(Node node){
        checkNode(node);
        return node.getCost();
    }

    public Set<Node> getNodes(){
        return Collections.unmodifiableSet(adjacencyMap.keySet());
    }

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

    public Set<Node> getNeighbors(Node node){
        Set<Node> neighbors = new HashSet<>();
        for(Edge edge : getEdges(node)){
            neighbors.add(edge.getB());
        }
        return neighbors;
    }

    public Set<Edge> getEdges(Node node){
        checkNode(node);
        return Collections.unmodifiableSet(adjacencyMap.get(node));
    }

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

    public boolean removeEdge(Node a, Node b){
        checkNode(a);
        checkNode(b);
        boolean removed1 = adjacencyMap.get(a).remove(new Edge(a, b));
        boolean removed2 = adjacencyMap.get(b).remove(new Edge(b, a));
        return removed1 && removed2;
    }

    public void removeAllEdges(Node a){
        checkNode(a);
        for(Edge edge : new HashSet<>(getEdges(a))){
            removeEdge(a, edge.getB());
        }
    }

    public boolean updateWeight(Node b, Node.TileObject tileObject){
        checkNode(b);
        if(tileObject == null){
            throw new NullPointerException("Tile Object cannot be null.");
        }
        return b.setTileObject(tileObject);
    }

    public boolean hasEdge(Node a, Node b){
        if(!hasNode(a) || !hasNode(b)){
            return false;
        }
        return adjacencyMap.get(a).contains(new Edge(a, b)) && adjacencyMap.get(b).contains(new Edge(b, a));
    }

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

    public boolean hasNode(Node node){
        if(node == null){
            throw new NullPointerException("Node cannot be null.");
        }
        return adjacencyMap.containsKey(node);
    }

    public boolean hasNode(int row, int col) {
        String id = row + "," + col;
        return positionMap.containsKey(id);
    }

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

    public void plantTree(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.GRASS)){
            updateWeight(node, Node.TileObject.TREE);
            removeAllEdges(node);
            return;
        }
        throw new IllegalArgumentException("Cannot plant tree on a non-grass tile.");
    }

    public void placeCar(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.ROAD)){
            updateWeight(node, Node.TileObject.CAR);
            return;
        }
        throw new IllegalArgumentException("Cannot place car on a non-road tile.");
    }

    public void placeLog(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.RIVER)){
            updateWeight(node, Node.TileObject.LOG);
            return;
        }
        throw new IllegalArgumentException("Cannot place log on a non-river tile.");
    }

    public void placeLilypad(int row, int col){
        Node node = getNodeAtPosition(row, col);
        if(node.getTileType().equals(Node.TileType.RIVER)){
            updateWeight(node, Node.TileObject.LILYPAD);
            return;
        }
        throw new IllegalArgumentException("Cannot place lilypad on a non-river tile.");
    }

    public void clearTileObject(int row, int col){
        updateWeight(getNodeAtPosition(row, col), Node.TileObject.NONE);
        return;
    }

    public int getTotalTrees() {
        int trees = 0;
        for (Node node : this.adjacencyMap.keySet()) {
            if (node.getTileObject().equals(Node.TileObject.TREE)) trees += 1;
        }
        return trees;
    }

    public Node getStart() {
        for (Node node : this.adjacencyMap.keySet()) {
            if (node.getTileType().equals(Node.TileType.START)) return node;
        }
        return null;
    }

    public Node getGoal() {
        for (Node node : this.adjacencyMap.keySet()) {
            if (node.getTileType().equals(Node.TileType.GOAL)) return node;
        }
        return null;
    }
}