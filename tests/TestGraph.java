import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

/**
 * Test suite for the graph class
 * @author Gabe Nathe
 * @version 1.0
 */
public class TestGraph{
    private Graph g;
    private Node node1, node2, node3, node4, node5, node6, node7, node8, node9, node10;
    private List<Node> nodes;

    /**
     * Setup method that runs before each test.
     * Creates an empty graph initializes nodes of each compatible tile and object combination.
     */
    @BeforeEach 
    public void setUp(){
        g = new Graph();
        node1 = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
        node2 = new Node(Node.TileType.GRASS, 0, 1, Node.TileObject.TREE);
        node3 = new Node(Node.TileType.ROAD, 1, 0, Node.TileObject.NONE);
        node4 = new Node(Node.TileType.ROAD, 1, 1, Node.TileObject.CAR);
        node5 = new Node(Node.TileType.RIVER, 2, 0, Node.TileObject.NONE);
        node6 = new Node(Node.TileType.RIVER, 2, 1, Node.TileObject.LOG);
        node7 = new Node(Node.TileType.RIVER, 2, 2, Node.TileObject.LILYPAD);
        node8 = new Node(Node.TileType.START, 0, 2, Node.TileObject.NONE);
        node9 = new Node(Node.TileType.GOAL, 3, 0, Node.TileObject.NONE);
        node10 = new Node(Node.TileType.GRASS, 4, 0, Node.TileObject.NONE);
        nodes = new ArrayList<>();
        nodes.add(node1); nodes.add(node2); nodes.add(node3); nodes.add(node4); nodes.add(node5);
        nodes.add(node6); nodes.add(node7); nodes.add(node8); nodes.add(node9);
    }

    /**
     * Testing the getter method for the size of the graph returns the proper size, including an empty
     * graph and before and after changing the size of the graph.
     */
    @Test 
    public void testGetSize(){
        assertEquals(0, g.getSize());
        fillMapNodes();
        assertEquals(9, g.getSize());
        g.removeNode(node1);
        assertEquals(8, g.getSize());
        g.addNode(node1);
        assertEquals(9, g.getSize());

    }

    /**
     * Testing that the getNeighbors() method returns the proper list of a node's neighbors.
     */
    @Test 
    public void testGetNeighbors(){
        fillMapNodes(); 
        assertEquals(new HashSet<>(), g.getNeighbors(node1));
        fillMapEdges();
        Set<Node> neighbors1 = new HashSet<>();
        neighbors1.add(node2); neighbors1.add(node3);
        assertEquals(neighbors1, g.getNeighbors(node1));
    }

    /**
     * test that getNodeAtPosition throws for negative coordinates and nodes that don't exist in the
     * graph. Checks that the method returns the exact object at the location as well.
     */
    @Test 
    public void testGetNodeAtPosition(){
        assertThrows(IllegalArgumentException.class, ()-> g.getNodeAtPosition(0,0));
        assertThrows(IllegalArgumentException.class, ()-> g.getNodeAtPosition(-1, 0));
        assertThrows(IllegalArgumentException.class, ()-> g.getNodeAtPosition(0, -1));
        fillMapNodes(); 
        assertSame(node1, g.getNodeAtPosition(0,0));
        assertSame(node3, g.getNodeAtPosition(1,0));
        fillMapEdges();
        assertSame(node1, g.getNodeAtPosition(0,0));
        assertSame(node3, g.getNodeAtPosition(1,0));
        assertThrows(IllegalArgumentException.class, ()-> g.getNodeAtPosition(0,5));
    }

    /**
     * Test that any kind of node can be added to the graph, and nodes cannot exist in a position
     * where a node already exists.
     */
    @Test 
    public void testAddNodeOnceWorksTwiceThrows(){
        for(Node node : nodes){
            assertTrue(g.addNode(node));
            assertThrows(IllegalArgumentException.class, ()-> g.addNode(node));
        }

        Node nodeDup = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
        assertThrows(IllegalArgumentException.class, ()-> g.addNode(nodeDup));

        assertThrows(NullPointerException.class, ()-> g.addNode(null));
    }

    /**
     * Test that hasNode returns true when nodes exist, false when they don't and throws when null
     */
    @Test 
    public void testHasNode(){
        fillMapNodes();
        for(Node node : nodes){
            assertTrue(g.hasNode(node));
        }
        assertFalse(g.hasNode(node10));
        assertThrows(NullPointerException.class, ()-> g.hasNode(null));
    }

    /**
     * test that getNodes() properly returns the set of nodes in the graph's adjacencyMap,
     * and that the list is unmodifiable.
     */
    @Test 
    public void testGetNodes(){
        assertEquals(new HashSet<Node>(), g.getNodes());
        g.addNode(node1); g.addNode(node2); g.addNode(node3);
        Set<Node> nodes = new HashSet<>();
        nodes.add(node1); nodes.add(node2); nodes.add(node3);
        assertEquals(nodes, g.getNodes());

        assertThrows(UnsupportedOperationException.class, ()-> g.getNodes().remove(node1));
    }

    /**
     * Test that getNodeCost() returns the proper cost of each node and throws appropriately.
     */
    @Test 
    public void testGetNodeCost(){
        fillMapNodes();
        assertAll(
            ()-> assertEquals(1, g.getNodeCost(node1)),
            ()-> assertEquals(1, g.getNodeCost(node2)),
            ()-> assertEquals(2, g.getNodeCost(node3)),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node4)),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node5)),
            ()-> assertEquals(1, g.getNodeCost(node6)),
            ()-> assertEquals(1, g.getNodeCost(node7)),
            ()-> assertEquals(1, g.getNodeCost(node8)),
            ()-> assertEquals(1, g.getNodeCost(node9)),
            ()-> assertThrows(NullPointerException.class, ()-> g.getNodeCost(null)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.getNodeCost(node10))
        );
    }

    /**
     * Test that adding an edge between two valid nodes (where an edge does not currently exist)
     * returns true, while adding that same edge again returns false. Also checks that it throws for
     * null nodes and nodes that do not exist in the graph.
     */
    @Test
    public void testAddEdgeOnceTrueTwiceFalseAndThrows(){
        fillMapNodes();
        assertAll(
            ()-> assertTrue(g.addEdge(node1, node2)), ()-> assertFalse(g.addEdge(node1, node2)),
            ()-> assertTrue(g.getEdges(node1).contains(new Edge(node1, node2))),
            ()-> assertTrue(g.getEdges(node2).contains(new Edge(node2, node1))),
            ()-> assertTrue(g.addEdge(node1, node3)), ()-> assertFalse(g.addEdge(node1, node3)),
            ()-> assertTrue(g.getEdges(node1).contains(new Edge(node1, node3))),
            ()-> assertTrue(g.getEdges(node3).contains(new Edge(node3, node1))),
            ()-> assertTrue(g.addEdge(node3, node4)), ()-> assertFalse(g.addEdge(node3, node4)),
            ()-> assertTrue(g.getEdges(node3).contains(new Edge(node3, node4))),
            ()-> assertTrue(g.getEdges(node4).contains(new Edge(node4, node3))),
            ()-> assertTrue(g.addEdge(node3, node5)), ()-> assertFalse(g.addEdge(node3, node5)),
            ()-> assertTrue(g.getEdges(node3).contains(new Edge(node3, node5))),
            ()-> assertTrue(g.getEdges(node5).contains(new Edge(node5, node3))),
            ()-> assertTrue(g.addEdge(node5, node6)), ()-> assertFalse(g.addEdge(node5, node6)),
            ()-> assertTrue(g.getEdges(node5).contains(new Edge(node5, node6))),
            ()-> assertTrue(g.getEdges(node6).contains(new Edge(node6, node5))),
            ()-> assertTrue(g.addEdge(node6, node7)), ()-> assertFalse(g.addEdge(node6, node7)),
            ()-> assertTrue(g.getEdges(node6).contains(new Edge(node6, node7))),
            ()-> assertTrue(g.getEdges(node7).contains(new Edge(node7, node6))),
            ()-> assertTrue(g.addEdge(node2, node8)), ()-> assertFalse(g.addEdge(node2, node8)),
            ()-> assertTrue(g.getEdges(node2).contains(new Edge(node2, node8))),
            ()-> assertTrue(g.getEdges(node8).contains(new Edge(node8, node2))),
            ()-> assertTrue(g.addEdge(node5, node9)), ()-> assertFalse(g.addEdge(node5, node9)),
            ()-> assertTrue(g.getEdges(node5).contains(new Edge(node5, node9))),
            ()-> assertTrue(g.getEdges(node9).contains(new Edge(node9, node5))),
            ()-> assertThrows(NullPointerException.class, ()-> g.addEdge(node1, null)),
            ()-> assertThrows(NullPointerException.class, ()-> g.addEdge(null, node2)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.addEdge(node1, node1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.addEdge(node1, node10))
        );
    }

    /**
     * Test that hasEdge() returns true for all nodes with edges between each other and false for nodes
     * that do not have edges. Throws for checking null.
     */
    @Test 
    public void testHasEdge(){
        fillMapNodes(); fillMapEdges();
        assertAll(
            ()-> assertTrue(g.hasEdge(node1, node2)),
            ()-> assertTrue(g.hasEdge(node1, node3)),
            ()-> assertTrue(g.hasEdge(node3, node4)),
            ()-> assertTrue(g.hasEdge(node3, node5)),
            ()-> assertTrue(g.hasEdge(node5, node6)),
            ()-> assertTrue(g.hasEdge(node6, node7)),
            ()-> assertTrue(g.hasEdge(node2, node8)),
            ()-> assertTrue(g.hasEdge(node5, node9)),
            ()-> assertFalse(g.hasEdge(node1, node9)),
            ()-> assertFalse(g.hasEdge(node1, node10)),
            ()-> assertFalse(g.hasEdge(node10, node1)),
            ()-> assertThrows(NullPointerException.class, ()-> g.hasEdge(null, node1))
        );
    }

    /**
     * Test that getEdges() properly returns a given node's set of edges. Checks that adding an edge
     * is also tracked, and that asking for the edges of a null node or a node that is not in the graph
     * throws. Checks that the list is unmodifiable as well.
     */
    @Test 
    public void testGetEdges(){
        fillMapNodes();
        assertEquals(new HashSet<Edge>(), g.getEdges(node1));
        g.addEdge(node1, node2); g.addEdge(node1, node3);
        Set<Edge> edges = new HashSet<>();
        edges.add(new Edge(node1, node2)); edges.add(new Edge(node1, node3));
        assertAll(
            ()-> assertEquals(edges, g.getEdges(node1)),
            ()-> assertThrows(NullPointerException.class, ()-> g.getEdges(null)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.getEdges(node10)),
            ()-> assertThrows(UnsupportedOperationException.class, ()-> g.getEdges(node1).remove(new Edge(node1, node2)))
        );
    }

    /**
     * Test that removedEdge() properly removes both edges between two nodes. Checks that edges going
     * both directions are removed, throws for removing edges between a node an itself or a node that
     * does not exist in the graph, and throws for null.
     */
    @Test 
    public void testRemoveEdge(){
        fillMapNodes(); fillMapEdges();
        assertAll(
            ()-> assertTrue(g.removeEdge(node1, node2)),
            ()-> assertFalse(g.hasEdge(node1, node2)),
            ()-> assertFalse(g.getEdges(node1).contains(new Edge(node1, node2))),
            ()-> assertFalse(g.getEdges(node2).contains(new Edge(node2, node1))),
            ()-> assertFalse(g.removeEdge(node1, node2)),
            ()-> assertFalse(g.removeEdge(node1, node9)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.removeEdge(node1, node1)),
            ()-> assertThrows(NullPointerException.class, ()-> g.removeEdge(node1, null)),
            ()-> assertThrows(NullPointerException.class, ()-> g.removeEdge(null, node1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.removeEdge(node1, node10))
        );
    }

    /**
     * Test that removeAllEdges removes all the edges of a given node, both the ones point from it and
     * the ones pointing to it. Throws for nodes that don't exist in the graph and null.
     */
    @Test 
    public void testRemoveAllEdges(){
        assertThrows(IllegalArgumentException.class, ()-> g.removeAllEdges(node1));
        assertThrows(NullPointerException.class, ()-> g.removeAllEdges(null));
        fillMapNodes(); fillMapEdges();
        g.removeAllEdges(node1);
        assertEquals(new HashSet<Edge>(), g.getEdges(node1));
        g.removeAllEdges(node1);
        assertEquals(new HashSet<Edge>(), g.getEdges(node1));
        assertSame(node1, g.getNodeAtPosition(0,0));
        assertEquals(1, g.getNodeCost(node1));
        assertFalse(g.getEdges(node2).contains(new Edge(node2, node1)));
    }

    /**
     * Test that updateWeight properly adjusts the tile object and cost of a node appropriately. 
     * Every compatible instance is checked, and every incompatible attempt is made to show that
     * original tile object and cost remain unchanged.
     */
    @Test 
    public void testUpdateWeight(){
        fillMapNodes(); fillMapEdges();
        assertAll(
            ()-> assertTrue(g.updateWeight(node3, Node.TileObject.CAR)),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node3)),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node1, node3).getWeight()),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node4, node3).getWeight()),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node5, node3).getWeight()),
            ()-> assertEquals(1, g.getEdge(node3, node1).getWeight()),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node3, node5).getWeight())
        );
        assertAll(
            ()-> assertTrue(g.updateWeight(node5, Node.TileObject.LOG)),
            ()-> assertEquals(1, g.getNodeCost(node5)),
            ()-> assertEquals(1, g.getEdge(node3, node5).getWeight()),
            ()-> assertEquals(1, g.getEdge(node6, node5).getWeight()),
            ()-> assertEquals(1, g.getEdge(node9, node5).getWeight()),
            ()-> assertEquals(1, g.getEdge(node5, node6).getWeight()),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node5, node3).getWeight())
        );
        assertAll(
            ()-> assertTrue(g.updateWeight(node3, Node.TileObject.NONE)),
            ()-> assertEquals(2, g.getNodeCost(node3)),
            ()-> assertEquals(2, g.getEdge(node1, node3).getWeight()),
            ()-> assertEquals(2, g.getEdge(node4, node3).getWeight()),
            ()-> assertEquals(2, g.getEdge(node5, node3).getWeight()),
            ()-> assertEquals(1, g.getEdge(node3, node5).getWeight())
        );
        assertAll(
            ()-> assertTrue(g.updateWeight(node5, Node.TileObject.NONE)),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node5)),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node3, node5).getWeight()),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node6, node5).getWeight()),
            ()-> assertEquals(Node.DEATH_COST, g.getEdge(node9, node5).getWeight()),
            ()-> assertEquals(2, g.getEdge(node5, node3).getWeight())
        );
        assertAll(
            ()-> assertThrows(NullPointerException.class, ()-> g.updateWeight(null, Node.TileObject.NONE)),
            ()-> assertThrows(NullPointerException.class, ()-> g.updateWeight(node1, null)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.updateWeight(node10, Node.TileObject.NONE)),
            ()-> assertFalse(g.updateWeight(node1, Node.TileObject.CAR)),
            ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
            ()-> assertEquals(1, g.getNodeCost(node1)),
            ()-> assertFalse(g.updateWeight(node1, Node.TileObject.LOG)),
            ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
            ()-> assertEquals(1, g.getNodeCost(node1)),
            ()-> assertFalse(g.updateWeight(node1, Node.TileObject.LILYPAD)),
            ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
            ()-> assertEquals(1, g.getNodeCost(node1)),
            ()-> assertFalse(g.updateWeight(node3, Node.TileObject.LOG)),
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, g.getNodeCost(node3)),
            ()-> assertFalse(g.updateWeight(node3, Node.TileObject.LILYPAD)),
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, g.getNodeCost(node3)),
            ()-> assertFalse(g.updateWeight(node3, Node.TileObject.TREE)),
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, g.getNodeCost(node3)),
            ()-> assertFalse(g.updateWeight(node5, Node.TileObject.CAR)),
            ()-> assertEquals(Node.TileObject.NONE, node5.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node5)),
            ()-> assertFalse(g.updateWeight(node5, Node.TileObject.TREE)),
            ()-> assertEquals(Node.TileObject.NONE, node5.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node5))
        );
    }

    /**
     * Test that getEdge() properly returns the edge between two specified nodes, and throws
     * for null, for nodes that don't have edges, and nodes that don't exist in the graph.
     */
    @Test 
    public void testGetEdge(){
        fillMapNodes(); fillMapEdges();
        assertAll(
            ()-> assertEquals(new Edge(node1, node2), g.getEdge(node1, node2)),
            ()-> assertEquals(1, g.getEdge(node1, node2).getWeight()),
            ()-> assertThrows(NullPointerException.class, ()-> g.getEdge(null, node1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.getEdge(node1, node9)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.getEdge(node1, node10))
        );
    }

    /**
     * Test that removeNode() properly removes a node from the graph and deletes all edges pointing
     * to and from it.
     */
    @Test 
    public void testRemoveNode(){
        fillMapNodes(); fillMapEdges();
        assertAll(
            ()-> assertTrue(g.removeNode(node1)),
            ()-> assertFalse(g.hasNode(node1)),
            ()-> assertFalse(g.getEdges(node3).contains(new Edge(node3, node1))),
            ()-> assertFalse(g.getEdges(node2).contains(new Edge(node2, node1))),
            ()-> assertTrue(g.hasNode(node2)),
            ()-> assertTrue(g.hasNode(node3)),
            ()-> assertTrue(g.getEdges(node3).contains(new Edge(node3, node4))),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.getEdge(node1, node2)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.getEdge(node2, node1)),
            ()-> assertThrows(NullPointerException.class, ()-> g.removeNode(null)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.removeNode(node10)),
            ()-> assertTrue(g.addNode(node1)),
            ()-> assertEquals(new HashSet<>(), g.getEdges(node1))
        );
    }

    /**
     * Test that plantTree() properly sets the object of a plantable tile to a TREE and removes
     * all of that nodes edges, both those pointing from it and to it. Throws for negative coordinates
     * and nodes that don't exist in the graph.
     */
    @Test 
    public void testPlantTree(){
        assertThrows(IllegalArgumentException.class, ()-> g.plantTree(0,0));
        fillMapNodes(); fillMapEdges();
        assertThrows(IllegalArgumentException.class, ()-> g.plantTree(-1, 0));
        assertThrows(IllegalArgumentException.class, ()-> g.plantTree(0, -1));
        assertThrows(IllegalArgumentException.class, ()-> g.plantTree(0,5));
        g.plantTree(0,0);
        assertEquals(Node.TileObject.TREE, node1.getTileObject());
        assertEquals(new HashSet<Edge>(), g.getEdges(node1));
        assertFalse(g.getEdges(node2).contains(new Edge(node2, node1)));
    }

    /**
     * Test all other helper methods involving placing or clearing other tile objects, including
     * placeCar(), placeLog(), placeLilypad(), and clearTIleObject(). All throw for nodes that don't 
     * exist in the graph, negative coordinates, and that invalid combinations leave the original tile
     * and it's cost unchanged.
     */
    @Test
    public void testPlacingObjects(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeCar(0,0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLog(0,0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLilypad(0,0))
        );
        fillMapNodes(); fillMapEdges();
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeCar(-1, 0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeCar(0, -1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeCar(0, 5)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeCar(0,0)),
            ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLog(-1, 0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLog(0, -1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLog(0, 5)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLog(0,0)),
            ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLilypad(-1, 0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLilypad(0, -1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLilypad(0, 5)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.placeLilypad(0,0)),
            ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.clearTileObject(-1, 0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.clearTileObject(0, -1)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> g.clearTileObject(0, 5))
        );
        g.placeCar(1,0); g.placeLog(2,0); 
        assertAll(
            ()-> assertEquals(Node.TileObject.CAR, node3.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node3)),
            ()-> assertEquals(Node.TileObject.LOG, node5.getTileObject()),
            ()-> assertEquals(1, g.getNodeCost(node5))
        );
        g.clearTileObject(1,0); g.clearTileObject(2, 0);
        assertAll(
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, g.getNodeCost(node3)),
            ()-> assertEquals(Node.TileObject.NONE, node5.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, g.getNodeCost(node5))
        );
        g.placeLilypad(2,0);
        assertAll(
            ()-> assertEquals(Node.TileObject.LILYPAD, node5.getTileObject()),
            ()-> assertEquals(1, g.getNodeCost(node5))
        );
    }




    //Helper Methods

    /**
     * Adds all the nodes from the list in the setup method to the graph.
     */
    public void fillMapNodes(){
        for(Node node : nodes){
            g.addNode(node);
        }
    }

    /**
     * Adds all the appropriate edges between the nodes in the test graph.
     */
    public void fillMapEdges(){
        g.addEdge(node1, node2); g.addEdge(node1, node3); g.addEdge(node3, node4);
        g.addEdge(node3, node5); g.addEdge(node5, node6); g.addEdge(node6, node7);
        g.addEdge(node2, node8); g.addEdge(node5, node9);
    }
}