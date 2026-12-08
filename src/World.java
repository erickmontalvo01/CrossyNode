import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class World {

    private final Graph graph;
    private Node player;
    private Node start;
    private Node goal;
    private int turnCounter = 0;

    public World(Graph graph, Node start, Node goal) {
        this.graph = graph;
        // need to place player on a tile with start
        this.start = start;
        this.goal = goal;
        this.turnCounter = 0; //not sure what this means yet
    }

    public Graph getGraph() {
        return this.graph;
    }

    public boolean goalConnected(Node node) {
        List<Node> order = Traversals.dfs(this.graph, node);
        return this.containsGoal(order);
    }

    public boolean canWin() {
        return canWin(this.player);
    }

    public boolean canWin(Node node) {
        List<Node> order = Traversals.dfs(this.graph, node, edge -> !edge.getB().isDeadly());
        return this.containsGoal(order);
    }

    public boolean trapped(Node node) {
        //List<Node> order = Traversals.dfs(this.graph, node, edge -> !edge.getB().isDeadly());
        //return order.size() == 1;
        return false;
    }

    public List<Node> plantableTiles(Node node) {
        List<Node> order = Traversals.dfs(this.graph, node);
        List<Node> plantable = new ArrayList<>();
        for (Node curr : order) {
            if (curr.isPlantable()) plantable.add(curr);
        }
        return plantable;
    }

    public void plantTrees() {
        // where to pick where to plant? random?
    }

    public boolean validGrid() {
        return goalConnected(this.start);
    }

    private boolean containsGoal(List<Node> order) {
        for (Node node : order) {
            if (node.isGoal()) return true;
        }
        return false;
    }

    public Map.Entry<List<Node>, Integer> getSafestPath(Graph graph, Node start) {
        return Traversals.dijkstra(graph, start, node -> node.isGoal(), Traversals.trackSafely);
    }
    

}