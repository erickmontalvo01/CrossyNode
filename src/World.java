import java.util.Set;
import java.util.HashSet;
import java.util.List;

public class World {

    private final Graph graph;
    private Set<Node> marked = new HashSet<>();

    public World(Graph graph) {
        this.graph = graph;
    }

    public Graph getGraph() {
        return this.graph;
    }


}