import java.util.List;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.PriorityQueue;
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

    public static Map.Entry<List<Node>, Integer> dijkstra(Graph graph, Node start, Predicate<Node> goal) {
        return dijkstra(graph, start, goal, edge -> true);
    }

    public static Map.Entry<List<Node>, Integer> dijkstra(Graph graph, Node start, Predicate<Node> goal, Predicate<Edge> canFollow) {
        if (graph == null) {
            throw new NullPointerException("Graph cannot be null.");
        }
        if (start == null) {
            throw new NullPointerException("Start cannot be null.");
        }
        if (goal == null) {
            throw new NullPointerException("Predicate goal cannot be null.");
        }
        if (canFollow == null) {
            throw new NullPointerException("Predicate canFollow cannot be null.");
        }
        if (!graph.hasNode(start)) {
            throw new IllegalArgumentException("Start does not exist in graph.");
        }

        Queue<Map.Entry<Node, Integer>> unsettledNodes = new PriorityQueue<>((entry1, entry2) -> Integer.compare(entry1.getValue(), entry2.getValue()));
        Set<Node> settledNodes = new HashSet<>();
        Map<Node, Integer> distance = new HashMap<>();
        Map<Node, Node> prev = new HashMap<>();
        List<Node> path = new ArrayList<>();

        for (Node node : graph.getNodes()) {
            distance.put(node, Integer.MAX_VALUE);
            prev.put(node, null);
        }
        
        unsettledNodes.offer(Map.entry(start, 0));
        distance.put(start, 0);
        prev.put(start, start);
        Node goalNode = null;

        while (!unsettledNodes.isEmpty()) {
            Map.Entry<Node, Integer> curr = unsettledNodes.poll();
            if (goal.test(curr.getKey())) {
                goalNode = curr.getKey();
                break;
            }
            if (!settledNodes.contains(curr.getKey())) {
                settledNodes.add(curr.getKey());
                for (Node node : graph.getNeighbors(curr.getKey())) {
                    Edge edge = graph.getEdge(curr.getKey(), node);
                    int next_distance = distance.get(curr.getKey()) + edge.getWeight();
                    if (next_distance < distance.get(node) && canFollow.test(edge)){
                        unsettledNodes.offer(Map.entry(node, next_distance));
                        distance.put(node, next_distance);
                        prev.put(node, curr.getKey());
                    }
                }
            }
        }

        if (goalNode == null) {
            return Map.entry(path, -1);
        }
        //solve for path
        Node current = goalNode;
        while (!current.equals(start)) {
            path.add(current);
            current = prev.get(current);
        }

        path.add(start);
        Collections.reverse(path);
        return Map.entry(path, distance.get(goalNode));
        
    }
}