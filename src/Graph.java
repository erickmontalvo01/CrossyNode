import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class Graph {

    public Map<Node, Set<Edge>> adjacencyMap;

    public Graph() {
        this.adjacencyMap = new HashMap<>();
    }
    

}