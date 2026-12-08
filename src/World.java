import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class World {

    private final Graph graph;
    private Node start;
    private Node goal;
    private Player player;
    private int turnCounter;

    public World(Graph graph) {
        this.graph = graph;
        this.setStart();
        this.setGoal();
        this.setPlayer();
        this.turnCounter = 0;
        if (!this.validGrid()) {
            throw new IllegalArgumentException("Grid is not valid.");
        }
    }

    public Graph getGraph() {
        return this.graph;
    }

    public void setPlayer() {
        player.setRow(start.getRow());
        player.setCol(start.getCol());
    }

    public void setStart() {
        this.start = this.graph.getStart();
    }

    public void setGoal() {
        this.goal = this.graph.getGoal();
    }

    public boolean goalConnected(Node node) {
        List<Node> order = Traversals.dfs(this.graph, node);
        return this.containsGoal(order);
    }

    public boolean canWin() {
        Node startPosition = null;
        for (Node node : this.graph.getNodes()) {
            if (node.getID().equals(this.player.getID())) {
                startPosition = node;
                break;
            }
        }
        List<Node> order = Traversals.dfs(this.graph, startPosition, Traversals.trackSafely);
        return this.containsGoal(order);
    }

    public boolean trapped(Node node) {
        //List<Node> order = Traversals.dfs(this.graph, node, edge -> !edge.getB().isDeadly());
        //return order.size() == 1;
        return false;
    }

    public List<Node> plantableTiles() {
        List<Node> order = Traversals.dfs(this.graph, this.start);
        List<Node> plantable = new ArrayList<>();
        for (Node curr : order) {
            if (curr.isPlantable()) plantable.add(curr);
        }
        return plantable;
    }

    public void plantTrees() {
        // where to pick where to plant? random?
        int everyOther = 0;
        for (Node node : this.plantableTiles()) {
            if (everyOther % 2 == 0) {
                this.graph.plantTree(node.getRow(), node.getCol());
            }
            everyOther += 1;
        }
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

    public Map.Entry<List<Node>, Integer> getSafestPath(Node start) {
        return Traversals.dijkstra(this.graph, start, node -> node.isGoal(), Traversals.trackSafely);
    }

}