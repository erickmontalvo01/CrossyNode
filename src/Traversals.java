import java.util.List;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.function.Predicate;

public class Traversals {

    public static final Predicate<Edge> trackSafely = edge -> !edge.getB().isDeadly();

    public static List<Node> getQuickestPath(Graph graph, Node start) {
        // Finds the shortest path between two specified nodes using bfs
        // backtracks from the goal and uses the bfs order to find a neighbor of the current
        // node that is one step up, repeating until the end is reached. relies on symmetric edges.
        return getQuickestPath(graph, start, edge -> true);
    }

    public static List<Node> getQuickestPath(Graph graph, Node start, Predicate<Edge> canFollow) {
        // Finds the shortest safe path between two specified nodes using bfs
        // backtracks from the goal and uses the bfsSafe order to find a neighbor of the current
        // node that is one step up, repeating until the end is reached. relies on symmetric edges.
        return getQuickestPathToNearest(graph, start, canFollow, node -> node.isGoal());
    }


    public static List<Node> getQuickestPathToNearest(Graph graph, Node start, Predicate<Edge> canFollow, Predicate<Node> isTileCombo) {
        // Finds the shortest safe path to a grass (safe) node using bfs
        // finds the nearest empty grass tile with the bfsSafe order and uses it to find
        // a neighbor of the current node that is one step up, repeating until the end is reached. 
        // relies on symmetric edges.
        if(start == null){
            throw new NullPointerException("Start cannot be null.");
        }
        if(graph == null){
            throw new NullPointerException("Graph cannot be null.");
        }
        if(!graph.hasNode(start)){
            throw new IllegalArgumentException("Start not in the graph.");
        }

        List<Node> order = bfs(graph, start, canFollow);
        Node goal = null;
        for(Node node : order){
            if(isTileCombo.test(node)){
                goal = node;
                break;
            }
        }
        if(goal == null){
            return new ArrayList<Node>();
        }
        List<Node> path = new ArrayList<>(List.of(goal));
        Node curr = goal;
        while (!curr.equals(start)) {
            Set<Node> neighbors = graph.getNeighbors(curr);
            for (Node node : order) {
                if (neighbors.contains(node)) {
                    path.add(node);
                    curr = node;
                    break;
                }
            }
        }
        return path.reversed();
    }


    public static List<Node> bfs(Graph graph, Node start) {
        return bfs(graph, start, edge -> true);
    }

    public static List<Node> bfs(Graph graph, Node start, Predicate<Edge> canFollow) {
        if(graph == null){
            throw new NullPointerException("Graph cannot be null.");
        }
        if(start == null){
            throw new NullPointerException("Start cannot be null.");
        }
        if(!graph.hasNode(start)){
            throw new IllegalArgumentException("Start is not in graph.");
        }

        Set<Node> visited = new HashSet<>();
        List<Node> order = new ArrayList<>();
        Queue<Node> queue = new ArrayDeque<>();

        queue.offer(start);
        while (!queue.isEmpty()) {
            Node popped = queue.poll();
            if (!visited.contains(popped)) {
                visited.add(popped);
                order.add(popped);
                for (Edge edge : graph.getEdges(popped)) {
                    if (!visited.contains(edge.getB()) && canFollow.test(edge)) {
                        queue.offer(edge.getB());
                    }
                }
            }
        }
        return order;
    }

    public static List<Node> dfs(Graph graph, Node start) {
        return dfs(graph, start, edge -> true);
    }

    public static List<Node> dfs(Graph graph, Node start, Predicate<Edge> canFollow) {
        if (graph == null) {
            throw new NullPointerException("Graph cannot be null.");
        }
        if (start == null) {
            throw new NullPointerException("Start cannot be null.");
        }
        if (canFollow == null) {
            throw new NullPointerException("Predicate cannot be null.");
        }
        if (!graph.hasNode(start)) {
            throw new IllegalArgumentException("Start is not in graph.");
        }
        List<Node> order = new ArrayList<>();
        Set<Node> visited = new HashSet<>();
        Deque<Node> stack = new ArrayDeque<>();

        stack.push(start);
        while (!stack.isEmpty()) {
            Node current = stack.pop();
            if (visited.contains(current)) continue;
            visited.add(current);
            order.add(current);
            for (Edge edge : graph.getEdges(current)) {
                if (!visited.contains(edge.getB()) && canFollow.test(edge)) {
                    stack.push(edge.getB());
                }
            }
        }
        return order;
    }


    public static List<Node> dfs_recursive(Graph graph, Node start) {
        Set<Node> visited = new HashSet<>();
        List<Node> order = new ArrayList<>();

        dfsHelper(graph, start, visited, order);

        return order;
    }

    public static void dfsHelper(Graph graph, Node current, Set<Node> visited, List<Node> order) {
        visited.add(current);
        order.add(current);
        for (Edge edge : graph.getEdges(current)) {
            if (!visited.contains(edge.getB())) {
                dfsHelper(graph, edge.getB(), visited, order);
            }
        }
    }


    public static List<Node> dijkstra() {
        return new ArrayList<Node>();
    }
}