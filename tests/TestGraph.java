import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestGraph{
    private Graph g;
    private Node node1, node2, node3, node4, node5, node6, node7, node8, node9, node10;
    private List<Node> nodes;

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

    @Test 
    public void testGetNeighbors(){
        fillMapNodes(); 
        assertEquals(new HashSet<>(), g.getNeighbors(node1));
        fillMapEdges();
        Set<Node> neighbors1 = new HashSet<>();
        neighbors1.add(node2); neighbors1.add(node3);
        assertEquals(neighbors1, g.getNeighbors(node1));
    }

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

    @Test 
    public void testAddNodeOnceWorksTwiceThrows(){
        // test that any kind of node can be added to the graph, and nodes cannot exist in a position
        // where a node already exists
        for(Node node : nodes){
            assertTrue(g.addNode(node));
            assertThrows(IllegalArgumentException.class, ()-> g.addNode(node));
        }

        Node nodeDup = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
        assertThrows(IllegalArgumentException.class, ()-> g.addNode(nodeDup));

        assertThrows(NullPointerException.class, ()-> g.addNode(null));
    }

    @Test 
    public void testHasNode(){
        // test that hasNode returns true when nodes exist, false when they don't, and throws when null
        fillMapNodes();
        for(Node node : nodes){
            assertTrue(g.hasNode(node));
        }
        assertFalse(g.hasNode(node10));
        assertThrows(NullPointerException.class, ()-> g.hasNode(null));
    }

    @Test 
    public void testGetNodes(){
        // test that getNodes() properly returns the set of nodes in the map
        assertEquals(new HashSet<Node>(), g.getNodes());
        g.addNode(node1); g.addNode(node2); g.addNode(node3);
        Set<Node> nodes = new HashSet<>();
        nodes.add(node1); nodes.add(node2); nodes.add(node3);
        assertEquals(nodes, g.getNodes());

        assertThrows(UnsupportedOperationException.class, ()-> g.getNodes().remove(node1));
    }

    @Test 
    public void testGetNodeCost(){
        // test that getNodeCost() returns the proper cost of each node and throws appropriately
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
    public void fillMapNodes(){
        for(Node node : nodes){
            g.addNode(node);
        }
    }

    public void fillMapEdges(){
        g.addEdge(node1, node2); g.addEdge(node1, node3); g.addEdge(node3, node4);
        g.addEdge(node3, node5); g.addEdge(node5, node6); g.addEdge(node6, node7);
        g.addEdge(node2, node8); g.addEdge(node5, node9);
    }
}