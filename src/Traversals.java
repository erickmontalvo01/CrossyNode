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

/**
 * Various traversal methods for graphs applying the algorithms of
 * Breadth-First Search (BFS)
 * Depth-First Search (DFS)
 * Dijkstra's Algorithm
 *
 * @author Erick Montalvo
 * @author Gabe Nathe
 * @version 1.0
 */
public class Traversals {

    /** A predicate constant for tracking nodes safely throughout any given graph. */
    public static final Predicate<Edge> trackSafely = edge -> !edge.getB().isDeadly() && !edge.getB().isBlocked();

    /**
     * Finds the shortest path between two specified nodes using BFS and backtracks from the goal and uses the 
     * BFS order to find a neighbor of the current nnode that is one step up, repeating until the end is reached. 
     * Relies on symmetric edges.
     * 
     * @param graph the graph to traverse 
     * @param start the starting node
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the quickest path as a list of nodes
     */
    public static List<Node> getQuickestPath(Graph graph, Node start) {
        return getQuickestPath(graph, start, edge -> true);
    }

    /**
     * Finds the shortest safe path between two specified nodes using BFS and backtracks from the goal and uses the 
     * BFS safe order to find a neighbor of the current node that is one step up, repeating until the end is reached. 
     * Relies on symmetric edges.
     * 
     * @param graph the graph to traverse
     * @param start the starting node
     * @param canFollow the predicate to determine if an edge can be followed
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the quickest path as a list of nodes
     */
    public static List<Node> getQuickestPath(Graph graph, Node start, Predicate<Edge> canFollow) {
        return getQuickestPathToNearest(graph, start, canFollow, node -> node.isGoal());
    }

    /**
     * Finds the shortest safe path to a grass (safe) node using BFS and finds the nearest empty grass tile with the 
     * BFS safe order and uses it to finds a neighbor of the current node that is one step up, repeating until the end is reached. 
     * Relies on symmetric edges.
     * 
     * @param graph the graph to traverse
     * @param start the starting node
     * @param canFollow the predicate to determine if an edge can be followed
     * @param isTileCombo the predicate to determine if a node is a target tile
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the quickest path as a list of nodes
     */
    public static List<Node> getQuickestPathToNearest(Graph graph, Node start, Predicate<Edge> canFollow, Predicate<Node> isTileCombo) {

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

    /**
     * Generic BFS implementation that calls the same BFS method, with a predicate.
     * This implementation ignores the weights of the edges.
     * 
     * @param graph the graph to traverse
     * @param start the starting node
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the nodes in the order they were visited
     */
    public static List<Node> bfs(Graph graph, Node start) {
        return bfs(graph, start, edge -> true);
    }

    /**
     * BFS implementation that traverses through a graph, depending on the predicate to
     * determine which edges are allowed to be followed. Given a starting node.
     * 
     * @param graph the graph to traverse
     * @param start the starting node
     * @param canFollow the predicate to determine if an edge can be followed
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the nodes in the order they were visited
     */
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

    /**
     * Generic DFS implementation that calls the same DFS method, with a predicate.
     * This implementation ignores the weights of the edges.
     *
     * @param graph the graph to traverse
     * @param start the starting node
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the nodes in the order they were visited
     */
    public static List<Node> dfs(Graph graph, Node start) {
        return dfs(graph, start, edge -> true);
    }

    /**
     * DFS implementation that traverses through a graph, depending on the predicate to
     * determine which edges are allowed to be followed. Given a starting node.
     *
     * @param graph the graph to traverse
     * @param start the starting node
     * @param canFollow the predicate to determine if an edge can be followed
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the nodes in the order they were visited
     */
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

    /**
     * Recursive implementation of DFS that traverses through a graph starting from a given node.
     *
     * @param graph the graph to traverse
     * @param start the starting node
     * @return the nodes in the order they were visited
     */
    public static List<Node> dfs_recursive(Graph graph, Node start) {
        Set<Node> visited = new HashSet<>();
        List<Node> order = new ArrayList<>();

        dfsHelper(graph, start, visited, order);

        return order;
    }

    /**
     * Helper method for the recursive DFS implementation.
     *
     * @param graph the graph to traverse
     * @param current the current node
     * @param visited the set of visited nodes
     * @param order the list of nodes in the order they were visited
     */
    public static void dfsHelper(Graph graph, Node current, Set<Node> visited, List<Node> order) {
        visited.add(current);
        order.add(current);
        for (Edge edge : graph.getEdges(current)) {
            if (!visited.contains(edge.getB())) {
                dfsHelper(graph, edge.getB(), visited, order);
            }
        }
    }
    
    /**
     * Implements Dijkstra's algorithm to find the shortest path in a weighted graph. 
     * Ignores edge weights and treats all edges as having the same weight by passing a predicate that always returns true.
     * 
     * @param graph the graph to traverse
     * @param start the starting node
     * @param goal the predicate to determine if a node is the goal
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the shortest path and its distance as a Map.Entry
     */
    public static Map.Entry<List<Node>, Integer> dijkstra(Graph graph, Node start, Predicate<Node> goal) {
        return dijkstra(graph, start, goal, edge -> true);
    }

    /**
     * Implements Dijkstra's algorithm to find the shortest path in a weighted graph given a 
     * predicate to determine which goal node to target and which edges can be followed.
     *
     * @param graph the graph to traverse
     * @param start the starting node
     * @param goal the predicate to determine if a node is the goal
     * @param canFollow the predicate to determine if an edge can be followed
     * @throws NullPointerException if any of the parameters are null
     * @throws IllegalArgumentException if the starting node does not exist in the graph
     * @return the shortest path and its distance as a Map.Entry
     */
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
                    int nextDistance = distance.get(curr.getKey()) + edge.getWeight();
                    if (nextDistance < distance.get(node) && canFollow.test(edge)){
                        unsettledNodes.offer(Map.entry(node, nextDistance));
                        distance.put(node, nextDistance);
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