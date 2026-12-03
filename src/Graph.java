import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

public class Graph {

    public Map<Node, Set<Edge>> adjacencyMap;

    public Graph() {
        this.adjacencyMap = new HashMap<>();
    }

    public void checkNode(Node node){
        if(node == null){
            throw new NullPointerException("Node cannot be null.");
        }
        if(!adjacencyMap.containsKey(node)){
            throw new IllegalArgumentException("Node is not in the map.");
        }
    }

    public int getWeight(Node node){
        checkNode(node);
        return node.getCost();
    }

    public void getNodes(){

    }

    public Set<Edge> getNeighbors(Node node){
        checkNode(node);
        return adjacencyMap.get(node);
    }

    public boolean addEdge(Node a, Node b) {
        checkNode(a);
        checkNode(b);
        adjacencyMap.get(a).add(new Edge(a, b));
        adjacencyMap.get(b).add(new Edge(b, a));
        return true;
    }

    public boolean removeEdge(Node a, Node b){
        checkNode(a);
        checkNode(b);
        adjacencyMap.get(a).remove(new Edge(a, b));
        adjacencyMap.get(b).remove(new Edge(b, a));
        return false;
    }

    public boolean updateWeight(){
        return false;
    }

    public boolean hasEdge(Node a, Node b){
        checkNode(a);
        checkNode(b);
        return adjacencyMap.get(a).contains(new Edge(a, b)) && adjacencyMap.get(b).contains(new Edge(b, a));
    }

    public boolean addNode(Node node){
        if(node == null){
            throw new NullPointerException("Cannot add null node.");
        }
        if(adjacencyMap.containsKey(node)){
            throw new IllegalArgumentException("Cannot add node that already exists.");
        }
        adjacencyMap.put(node, new HashSet<Edge>());
        return true;
    }

    public boolean hasNode(){
        return false;
    }

    public boolean removeNode(){
        return false;
    }
}