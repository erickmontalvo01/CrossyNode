import java.util.Set;
import java.util.HashSet;

public class World {

    private final Graph graph;
    private Set<Node> marked = new HashSet<>();

    public World(Graph graph) {
        this.graph = graph;
    }

    public Graph getGraph() {
        return this.graph;
    }

    public boolean dfs(Node start) {
        if (marked.size() == this.graph.size()) {
            return true;
        } else {
            marked.add(start);
            for (Edge edge : this.graph.getEdges(start)) {
                if (!marked.contains(edge.getB())) {
                    dfs(edge.getB());
                }
            }
        }
        
    }

    public boolean dfs_iter() {
        return false;
    }

    public boolean bfs() {
        return false;
    }

    public boolean djikstra() {
        return false;
    }
}