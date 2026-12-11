import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

/**
 * Test suite for the dijkstra method in Class Traversals.
 * 
 * Tests dijkstra with small and large graphs, dynamic changes, and unreachable goals.
 * 
 * @author Gabe Nathe
 * @version 1.0
 */
public class TestDijkstra{
    private Graph graph, smallGraph;
    private Node nodeStart, nodeGoal, outsideNode;
    private Map.Entry<List<Node>, Integer> pathWithCost;

    /**
     * Setup method to run before each test, initializes and fills a large and small test graph, both
     * with depictions at the bottom of the file. Stores the start and goal nodes of the large graph,
     * and runs the generic dijkstra method on the large graph.
     */
    @BeforeEach 
    public void setUp(){
        graph = new Graph();
        smallGraph = new Graph();
        makeGraph();
        makeSmallGraph();
        nodeStart = graph.getNodeAtPosition(0,2);
        nodeGoal = graph.getNodeAtPosition(6, 1);
        pathWithCost = Traversals.dijkstra(graph, nodeStart, node -> node.equals(nodeGoal));
        outsideNode = new Node(Node.TileType.GRASS, 0, 10, Node.TileObject.NONE);
    }
    
    /**
     * Test that the dijkstra() method throws null for null graph, start, goal, and predicate, 
     * and throws illegal argument for a startNode that does not exist in the graph. Also asserts that
     * the proper length and cost of a full graph traversal are correct.
     */
    @Test
    public void testDijkstra() {
        assertAll(
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.dijkstra(null, nodeStart, goal -> goal.isGoal())),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.dijkstra(graph, null, goal -> goal.isGoal())),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.dijkstra(graph, nodeStart, null)),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal(), null)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.dijkstra(graph, outsideNode, goal -> goal.isGoal(), Traversals.trackSafely))
        );
        assertAll(
            ()-> assertEquals(10, pathWithCost.getValue()),
            ()-> assertEquals(10, pathWithCost.getKey().size())
        );
    }

    /**
     * Testing the dijkstra method with extra predicates, and making dynamic changes to the map to see
     * that the dijkstra traversal calculates the path and cost accordingly.
     */
    @Test 
    public void testDijkstraWithPredicate() {
        Map.Entry<List<Node>, Integer> predPathWithCost = Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal(), Traversals.trackSafely);
        assertAll(
            ()-> assertEquals(10, predPathWithCost.getValue()),
            ()-> assertEquals(10, predPathWithCost.getKey().size())
        );
        graph.placeCar(2,3);
        Map.Entry<List<Node>, Integer> predPathWithCostDeadly = Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal());
        Map.Entry<List<Node>, Integer> predPathWithCostSafe = Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal(), Traversals.trackSafely);
        assertAll(
            ()-> assertEquals(1006, predPathWithCostDeadly.getValue()),
            ()-> assertEquals(8, predPathWithCostDeadly.getKey().size()),
            ()-> assertEquals(-1, predPathWithCostSafe.getValue()),
            ()-> assertEquals(0, predPathWithCostSafe.getKey().size())
        );
    }

    /**
     * Testing dijkstra on a small 2x2 graph for predictable movements and to test small path scenarios.
     */
    @Test 
    public void testDijkstraWithSmallGraphs() {
        Map.Entry<List<Node>, Integer> pathJustStart = Traversals.dijkstra(graph, nodeStart, goal -> goal.equals(nodeStart));
        Map.Entry<List<Node>, Integer> pathOneForward = Traversals.dijkstra(graph, nodeStart, goal -> goal.equals(graph.getNodeAtPosition(1, 2)));
        Map.Entry<List<Node>, Integer> pathToFirstRoad = Traversals.dijkstra(graph, nodeStart, goal -> goal.equals(graph.getNodeAtPosition(2,3)));
        assertAll(
            ()-> assertEquals(0, pathJustStart.getValue()),
            ()-> assertEquals(1, pathJustStart.getKey().size()),
            ()-> assertEquals(1, pathOneForward.getValue()),
            ()-> assertEquals(2, pathOneForward.getKey().size()),
            ()-> assertEquals(4, pathToFirstRoad.getValue()),
            ()-> assertEquals(4, pathToFirstRoad.getKey().size())
        );

        Map.Entry<List<Node>, Integer> path = Traversals.dijkstra(smallGraph, smallGraph.getNodeAtPosition(0,0), goal -> goal.isGoal());
        assertAll(
            ()-> assertEquals(2, path.getValue()),
            ()-> assertEquals(3, path.getKey().size())
        );
        Map.Entry<List<Node>, Integer> path2 = Traversals.dijkstra(smallGraph, smallGraph.getNodeAtPosition(0,0), goal -> goal.equals(smallGraph.getNodeAtPosition(0,0)));
        assertAll(
            ()-> assertEquals(0, path2.getValue()),
            ()-> assertEquals(1, path2.getKey().size())
        );
        smallGraph.plantTree(0,1);
        Map.Entry<List<Node>, Integer> path3 = Traversals.dijkstra(smallGraph, smallGraph.getNodeAtPosition(0,0), goal -> goal.isGoal());
        assertAll(
            ()-> assertEquals(3, path3.getValue()),
            ()-> assertEquals(3, path3.getKey().size())
        );
        smallGraph.placeCar(1,0);
        Map.Entry<List<Node>, Integer> path4 = Traversals.dijkstra(smallGraph, smallGraph.getNodeAtPosition(0,0), goal -> goal.isGoal());
        assertAll(
            ()-> assertEquals(1001, path4.getValue()),
            ()-> assertEquals(3, path4.getKey().size())
        );
        Map.Entry<List<Node>, Integer> path5 = Traversals.dijkstra(smallGraph, smallGraph.getNodeAtPosition(0,0), goal -> goal.isGoal(), Traversals.trackSafely);
        assertAll(
            ()-> assertEquals(-1, path5.getValue()),
            ()-> assertEquals(0, path5.getKey().size())
        );
    }

    /**
     * Testing more dynamic graph changes on the dijkstra method to ensure that it returns properly.
     */
    @Test 
    public void testDijkstraDynamic() {
        assertAll(
            ()-> assertEquals(10, pathWithCost.getValue()),
            ()-> assertEquals(10, pathWithCost.getKey().size())
        );
        graph.clearTileObject(2,2);
        Map.Entry<List<Node>, Integer> path = Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal());
        assertAll(
            ()-> assertEquals(8, path.getValue()),
            ()-> assertEquals(8, path.getKey().size())
        );
        graph.clearTileObject(3,2);
        Map.Entry<List<Node>, Integer> path2 = Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal());
        assertAll(
            ()-> assertEquals(9, path2.getValue()),
            ()-> assertEquals(8, path2.getKey().size())
        );
        graph.placeLilypad(3,0); graph.placeLog(4,0); graph.clearTileObject(3,1);
        Map.Entry<List<Node>, Integer> path3 = Traversals.dijkstra(graph, nodeStart, goal -> goal.isGoal());
        assertAll(
            ()-> assertEquals(12, path3.getValue()),
            ()-> assertEquals(10, path3.getKey().size())
        );
    }

    //Helper Methods

    /**
     * Makes a row of nodes in the graph, 5 tiles long
     * @param tileType the type of tile that you want all the nodes in the row to be (uniform rows)
     * @param level the height of the row in the graph that is being added
     */
    public void makeRow(Node.TileType tileType, int level){
        for(int i=0; i<5; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

     /**
     * Fills in an empty graph with nodes and all of those nodes edges.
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
     * Helper method for makeGraph() that adds all the appropriate edges between nodes.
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

    //Test Graph
    // 6| [    Go            ]
    // 5| [Tr, Gr, Tr, Tr, Gr]
    // 4| [Ri, Lo, Ri, Lo, Ri]
    // 3| [Ri, Li, Li, Li, Ri]
    // 2| [Ro, Ro, Cr, Ro, Cr]
    // 1| [Gr, Tr, Gr, Gr, Tr]
    // 0| [        St        ]
    //   ---------------------
    //     0,  1,  2,  3,  4

    /**
     * Makes a small graph for more testing; creates and adds all nodes and edges.
     */
    public void makeSmallGraph(){
        Node node1 = new Node(Node.TileType.START, 0, 0, Node.TileObject.NONE);
        Node node2 = new Node(Node.TileType.GRASS, 0, 1, Node.TileObject.NONE);
        Node node3 = new Node(Node.TileType.ROAD, 1, 0, Node.TileObject.NONE);
        Node node4 = new Node(Node.TileType.GOAL, 1, 1, Node.TileObject.NONE);
        smallGraph.addNode(node1);
        smallGraph.addNode(node2);
        smallGraph.addNode(node3);
        smallGraph.addNode(node4);

        smallGraph.addEdge(node1, node2); smallGraph.addEdge(node1, node3);
        smallGraph.addEdge(node2, node4); smallGraph.addEdge(node3, node4);
    }

    //Small Graph
    // 1| [Ro  Go]
    // 0| [St  Gr]
    //    --------
    //    0    1
}