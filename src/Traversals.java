import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

public class Traversals {

    public Traversals() {

    }

    public List<Node> dfs(Graph graph, Node start) {
        List<Node> order = new ArrayList<>();
        Set<Node> visited = new HashSet<>();

        dfsHelper(graph, start, visited, order);

        return order;
    }

    public static void dfsHelper(Graph graph, Node start, Set<Node> visited, List<Node> order) {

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