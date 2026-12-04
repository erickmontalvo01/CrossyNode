import java.util.List;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;

public class Traversals {

    public static List<Node> getQuickestPath(Graph graph, Node start, Node goal) {
        List<Node> order = bfs(graph, start);
        List<Node> path = new ArrayList<>(List.of(goal));
        Node curr = goal;
        while (curr != start) {
            for (Node node : order) {
                if (graph.getNeighbors(node).contains(node)) {
                    path.add(node);
                    curr = node;
                    break;
                }
            }
        }
        return Collections.reverse(path);
    }

    public static List<Node> dfs(Graph graph, Node start) {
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

    public static List<Node> bfs(Graph graph, Node start) {
        Set<Node> visited = new HashSet<>();
        List<Node> order = new ArrayList<>();
        Queue<Node> queue = new ArrayDeque<>();

        queue.offer(start);
        while (queue.size() > 0) {
            Node popped = queue.poll();
            if (!visited.contains(popped)) {
                visited.add(popped);
                order.add(popped);
                for (Edge edge : graph.getEdges(popped)) {
                    if (!visited.contains(edge.getB())) {
                        queue.offer(edge.getB());
                    }
                }
            }
        }
        return order;
    }


    public static List<Node> djikstra() {
        return new ArrayList<Node>();
    }
}