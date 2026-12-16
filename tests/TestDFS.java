import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

/**
 * Test class for DFS functionality using JUnit.
 * 
 * @author Erick Montalvo
 * @version 1.0 
 */
public class TestDFS{

    /** Test graph */
    private Graph graph;

    /** Start and goal nodes for testing */
    private Node nodeStart, nodeGoal;

    /** Order of nodes visited by DFS represented as a list */
    private List<Node> order;

    /**
     * Sets up the test environment before each test method is executed.
     * Initializes all the instance variables, nodes, used in all test methods
     * and creates the test graph using the makeGraph method.
     * 
     * @see Graph#Graph()
     * @see Graph#getNodeAtPosition(int, int)
     * @see Traversals#dfs(Graph, Node)
     */
    @BeforeEach 
    public void setUp(){
        graph = new Graph();
        makeGraph();
        nodeStart = graph.getNodeAtPosition(0,2);
        nodeGoal = graph.getNodeAtPosition(6, 1);
        order = Traversals.dfs(graph, nodeStart);
    }

    /**
     * Tests the DFS functionality of the Traversals class.
     * It checks for various scenarios including null inputs,
     * order of nodes visited, and the presence of the goal node in the DFS order.
     * 
     * @see Traversals#dfs(Graph, Node)
     * @see Traversals#dfs_recursive(Graph, Node)
     */
    @Test
    public void testDFS() {
        assertAll("DFS",
            () -> assertThrows(NullPointerException.class, () -> Traversals.dfs(null, nodeStart)),
            () -> assertThrows(NullPointerException.class, () -> Traversals.dfs(graph, null)),
            () -> assertThrows(NullPointerException.class, () -> Traversals.dfs(null, null)),
            () -> {
                Set<Node> dfsOrderWithStack = new HashSet<>(order);
                Set<Node> dfsOrderWithRecursion = new HashSet<>(Traversals.dfs_recursive(graph, nodeStart));
                assertEquals(dfsOrderWithStack, dfsOrderWithRecursion);
            },
            () -> assertSame(nodeStart, order.get(0)),
            () -> assertEquals(new HashSet<Node>(order).size(), order.size()),
            () -> assertTrue(order.contains(nodeGoal)),
            () -> assertEquals(graph.getSize(), order.size() + graph.getTotalTrees())
        );
    }

    /**
     * Tests the DFS functionality of the Traversals class with a predicate.
     * It checks for various scenarios including different predicates,
     * order of nodes visited, and the presence of the goal node in the DFS order.
     * 
     * @see Traversals#dfs(Graph, Node, java.util.function.Predicate)
     * @see Traversals.trackSafely
     * @see Graph#getNodeAtPosition(int, int)
     * @see Edge#getB()
     * @see Node#isDeadly()
     * @see Node#getTileType()
     */
    @Test
    public void testDFSWithPredicate() {
        assertAll("DFSWithPredicate",
            () -> assertEquals(order, Traversals.dfs(graph, nodeStart, edge -> true)),
            () -> assertEquals(1, Traversals.dfs(graph, nodeStart, edge -> false).size()),
            () -> {
                List<Node> safeOrder = Traversals.dfs(graph, nodeStart, Traversals.trackSafely);
                int deadlyNodes = 0;
                for (Node node : safeOrder) {
                    if (node.isDeadly()) deadlyNodes += 1;
                }
                assertEquals(0, deadlyNodes);
                assertTrue(safeOrder.contains(nodeGoal));
                assertFalse(safeOrder.contains(graph.getNodeAtPosition(2,  2)));
            },
            () -> assertThrows(NullPointerException.class, () -> Traversals.dfs(graph, nodeStart, null)),
            () -> {
                List<Node> riverOrder = Traversals.dfs(graph, nodeStart, edge -> edge.getB().getTileType() != Node.TileType.RIVER);
                int riverNodes = 0;
                for (Node node : riverOrder) {
                    if (node.getTileType() == Node.TileType.RIVER) riverNodes += 1;
                }
                assertFalse(riverOrder.contains(nodeGoal));
                assertEquals(0, riverNodes);
            }
        );
    }

    /**
     * Tests the DFS functionality of the Traversals class with small graphs.
     * It checks for various scenarios including single-node graphs,
     * two-node graphs, and three-node graphs with different edge configurations.
     * 
     * @see Traversals#dfs(Graph, Node)
     * @see Graph#addNode(Node)
     * @see Graph#addEdge(Node, Node)
     * @see Graph#getNodeAtPosition(int, int)
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     */
    @Test 
    public void testDFSWithSmallGraphs() {
        assertAll("DFSWithSmallGraphs", 
            () -> {
                Graph graph = new Graph();
                graph.addNode(new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE));
                assertEquals(1, Traversals.dfs(graph, graph.getNodeAtPosition(0, 0)).size());
            },
            () -> {
                Graph graph = new Graph();
                graph.addNode(new Node(Node.TileType.GRASS, 0, 1, Node.TileObject.NONE));
                graph.addNode(new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE));
                assertEquals(1, Traversals.dfs(graph, graph.getNodeAtPosition(0, 0)).size());
            },
            () -> {
                Graph graph = new Graph();
                Node a = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
                Node b = new Node(Node.TileType.GRASS, 0, 2, Node.TileObject.NONE);
                Node c = new Node(Node.TileType.GRASS, 0, 3, Node.TileObject.NONE);
                List<Node> graphList = new ArrayList<>();
                graphList.add(a); graphList.add(b); graphList.add(c);
                graph.addNode(a); graph.addNode(b); graph.addNode(c);
                graph.addEdge(a, b); graph.addEdge(b, c);
                assertEquals(graphList, Traversals.dfs(graph, graph.getNodeAtPosition(0, 0)));
            },
            () -> {
                Graph graph = new Graph();
                Node a = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
                Node b = new Node(Node.TileType.GRASS, 0, 2, Node.TileObject.NONE);
                Node c = new Node(Node.TileType.GRASS, 0, 3, Node.TileObject.NONE);
                graph.addNode(a); graph.addNode(b); graph.addNode(c);
                graph.addEdge(a, b); 
                assertEquals(2, Traversals.dfs(graph, graph.getNodeAtPosition(0, 0)).size());
            }
        );
    }
    
    /**
     * Tests the dynamic behavior of the DFS functionality of the Traversals class.
     * It checks for various scenarios including adding and removing edges,
     * and the presence of nodes in the DFS order after modifications to the graph.
     * 
     * @see Traversals#dfs(Graph, Node)
     * @see Graph#removeEdge(Node, Node)
     * @see Graph#addEdge(Node, Node)
     * @see Graph#getNodeAtPosition(int, int)
     * @see Graph#getTotalTrees()
     * @see Graph#placeCar(int, int)
     * @see Node#setTileObject(Node.TileObject)
     */
    @Test 
    public void testDFSDynamic() {
        assertAll("DFSDynamic",
            () -> {
                Graph localGraph = graph;
                graph.removeEdge(nodeStart, localGraph.getNodeAtPosition(1, 2));
                assertEquals(1, Traversals.dfs(localGraph, nodeStart).size());
                graph.addEdge(nodeStart, localGraph.getNodeAtPosition(1, 2));
                assertEquals(localGraph.getSize(), Traversals.dfs(localGraph, nodeStart).size() + graph.getTotalTrees());
            },
            () -> {
                Graph localGraph = graph;
                localGraph.removeEdge(nodeGoal, localGraph.getNodeAtPosition(5, 1));
                List<Node> orderWithoutGoal = Traversals.dfs(localGraph, nodeStart);
                assertFalse(orderWithoutGoal.contains(nodeGoal));
                graph.addEdge(nodeGoal, localGraph.getNodeAtPosition(5, 1));
                assertTrue(Traversals.dfs(localGraph, nodeStart).contains(nodeGoal));
            },
            () -> {
                Graph localGraph = graph;
                Node node = localGraph.getNodeAtPosition(2, 3);
                localGraph.placeCar(2, 3);
                assertFalse(Traversals.dfs(localGraph, nodeStart, Traversals.trackSafely).contains(node));
                localGraph.getNodeAtPosition(2, 3).setTileObject(Node.TileObject.NONE);
                assertTrue(Traversals.dfs(localGraph, nodeStart, Traversals.trackSafely).contains(node));
            }
        );
    }   


    /**
     * Creates a row of nodes in the graph with the specified tile type and level.
     * 
     * @param tileType the type of tile for the nodes in the row
     * @param level the level of the nodes in the row
     * @see Graph#addNode(Node)
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     */
    public void makeRow(Node.TileType tileType, int level){
        for(int i=0; i<5; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

    /**
     * Creates the test graph with predefined nodes and edges for testing DFS functionality.
     * 
     * @see Graph#addNode(Node)
     * @see Graph#addEdge(Node, Node)
     * @see Graph#getNodeAtPosition(int, int)
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     * @see Graph#plantTree(int, int)
     * @see Graph#placeCar(int, int)
     * @see Graph#placeLilypad(int, int)
     * @see Graph#placeLog(int, int)
     */
    public void makeGraph(){
        graph.addNode(new Node(Node.TileType.START, 0, 2, Node.TileObject.NONE));
        makeRow(Node.TileType.GRASS, 1);
        makeRow(Node.TileType.ROAD, 2);
        makeRow(Node.TileType.RIVER, 3);
        makeRow(Node.TileType.RIVER, 4);
        makeRow(Node.TileType.GRASS, 5);
        graph.addNode(new Node(Node.TileType.GOAL, 6, 1, Node.TileObject.NONE));

        graph.addEdge(graph.getNodeAtPosition(0, 2), graph.getNodeAtPosition(1,2));
        graph.addEdge(graph.getNodeAtPosition(5, 1), graph.getNodeAtPosition(6,1));

        addAllGraphEdges();

        //hardcoding tree placement
        graph.plantTree(1,1); graph.plantTree(1, 4); graph.plantTree(5,3);
        graph.plantTree(5,0); graph.plantTree(5, 2);
        graph.placeCar(2,2); graph.placeCar(2,4);
        graph.placeLilypad(3,1); graph.placeLilypad(3,2); graph.placeLilypad(3,3);
        graph.placeLog(4,1); graph.placeLog(4,3);
    }

    /**
     * Adds all edges to the graph to ensure connectivity between nodes.
     * 
     * @see Graph#addEdge(Node, Node)
     * @see Graph#getNodeAtPosition(int, int)
     */
    public void addAllGraphEdges(){
        //Make i one less than the number of columns, j one less than the number of rows
        for(int i=0; i<4; i++){
            for(int j=1; j<5; j++){
                Node node1 = graph.getNodeAtPosition(j,i); 
                Node node2 = graph.getNodeAtPosition(j+1,i);
                Node node3 = graph.getNodeAtPosition(j, i+1);
                graph.addEdge(node1, node2);
                graph.addEdge(node1, node3);
            }
        }
        // fill in the top row
        for(int i=0; i<4; i++){
            Node node1 = graph.getNodeAtPosition(5,i);
            Node node2 = graph.getNodeAtPosition(5,i+1);
            graph.addEdge(node1, node2);
        }
        // fill in the rightmost column
        for(int j=1; j<5; j++){
            Node node1 = graph.getNodeAtPosition(j, 4);
            Node node2 = graph.getNodeAtPosition(j+1, 4);
            graph.addEdge(node1, node2);
        }
    }
}