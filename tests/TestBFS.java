import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

/**
 * Test suite for the BFS algorithm from Class Traversals, testing all implementations of BFS.
 * @author Gabe Nathe
 * @version 1.0
 */
public class TestBFS{
    private Graph graph, blank;
    private Node nodeStart, outsideNode;

    /**
     * Setup method to run before each test, initializes a full graph with edges (layout at the bottom
     * of the file), identifies the start node, makes a random separated node, and makes a blank graph.
     */
    @BeforeEach 
    public void setUp(){
        graph = new Graph();
        makeGraph();
        nodeStart = graph.getNodeAtPosition(0,2);
        outsideNode = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
        blank = new Graph(); // blank graph for testing
    }

    /**
     * Test that the getQuickestPath() method properly travevrses the test graph, console print outputs
     * are in place to trace the path on the graph image for comparison.
     * 
     * Throws for empty graph, null graph, Start node outside the graph, and null node
     */
    @Test
    public void testGetQuickestPath(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.getQuickestPath(blank, nodeStart)),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.getQuickestPath(null, nodeStart)),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.getQuickestPath(graph, null)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.getQuickestPath(graph, outsideNode)),
            ()-> assertEquals(1, Traversals.getQuickestPath(graph, graph.getNodeAtPosition(6,1)).size())
        );

        List<Node> qp = Traversals.getQuickestPath(graph, nodeStart);
        System.out.print("Quickest Path Regardless of Cost: ");
        for (Node node : qp){
            System.out.print(node.getID() + " ");
        }
        System.out.println();
        assertEquals(8, qp.size());
    }

    /**
     * Test that the getQuickestSafePath() method properly traverses the test graph given the predicate
     * to avoid all deadly tiles. Printing output in place to trace against the test graph image.
     * 
     * Tests dynamic changes to the map also change the output of the quickest safe path available.
     */
    @Test 
    public void testGetQuickestSafePath(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.getQuickestPath(blank, nodeStart, edge -> !edge.getB().isDeadly())),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.getQuickestPath(null, nodeStart, edge -> !edge.getB().isDeadly())),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.getQuickestPath(graph, null, edge -> !edge.getB().isDeadly())),
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.getQuickestPath(graph, outsideNode, edge -> !edge.getB().isDeadly())),
            ()-> assertEquals(1, Traversals.getQuickestPath(graph, graph.getNodeAtPosition(6,1), edge -> !edge.getB().isDeadly()).size())
        );

        List<Node> qsp = Traversals.getQuickestPath(graph, nodeStart, Traversals.trackSafely);
        System.out.print("Quickest Safe Path: ");
        for(Node node : qsp){
            System.out.print(node.getID() + " ");
        }
        System.out.println();
        assertEquals(10, qsp.size());

        graph.placeCar(2,3);
        List<Node> qspBlocked = Traversals.getQuickestPath(graph, nodeStart, Traversals.trackSafely);
        assertEquals(0, qspBlocked.size());

        graph.clearTileObject(2,3); graph.clearTileObject(3,2); graph.placeLog(4,2);
        List<Node> qspChanged = Traversals.getQuickestPath(graph, nodeStart, Traversals.trackSafely);
        System.out.print("New Quickest Safe Path: ");
        for(Node node : qspChanged){
            System.out.print(node.getID() + " ");
        }
        System.out.println();
        assertEquals(10, qspChanged.size());
    }

    /**
     * Tests to see if the getQuicketsPathToNearest() method properly traverses the test graph to find
     * any speficifed tileType given the predicate and to avoid all deadly tiles. Printing output in
     * place for tracing against the test graph.
     * 
     * Dynamic changes made to the graph to see if the path returned by the method adjusts accordingly.
     */
    @Test
    public void testGetQuickestPathToNearest(){
        nodeStart = graph.getNodeAtPosition(4,3);
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.getQuickestPathToNearest(blank, nodeStart, Traversals.trackSafely, node -> node.isPlantable())),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.getQuickestPathToNearest(null, nodeStart, Traversals.trackSafely, node -> node.isPlantable())),
            ()-> assertThrows(NullPointerException.class, ()-> Traversals.getQuickestPathToNearest(graph, null, Traversals.trackSafely, node -> node.isPlantable())),
            ()-> assertThrows(IllegalArgumentException.class, ()-> Traversals.getQuickestPathToNearest(graph, outsideNode, Traversals.trackSafely, node -> node.isPlantable())),
            ()-> assertEquals(1, Traversals.getQuickestPathToNearest(graph, graph.getNodeAtPosition(5,1), Traversals.trackSafely, node -> node.isPlantable()).size())
        );

        List<Node> qsptg = Traversals.getQuickestPathToNearest(graph, nodeStart, Traversals.trackSafely, node -> node.isPlantable());
        System.out.print("Quickest Safe Path To Grass From (4,3): ");
        for(Node node : qsptg){
            System.out.print(node.getID() + " ");
        }
        System.out.println();
        assertEquals(4, qsptg.size());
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
}