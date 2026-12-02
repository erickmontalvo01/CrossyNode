import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class Graph {

    public Map<Node, Set<Edge>> adjacencyMap;

    public Graph() {
        this.adjacencyMap = new HashMap<>();
    }

    public void addEdge(Node a, Node b, int weight) {

    }
    // TODO: removeNode(loop over every node's edges and remove ones pointing here)
    // TODO: addEdge, removeEdge, updateWeight, hasEdge, getWeight
    // TODO: getNodes (return a copy or unmodifiable view), getNeighbors


}