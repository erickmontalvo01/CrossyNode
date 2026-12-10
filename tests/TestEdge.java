import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

/**
 * Test class for functionality of Edge using JUnit.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class TestEdge{

    /** The starting node for the edge. */
    private Node start;

    /** The grass node with no object. */
    private Node grassNodeWithNone;

    /** The grass node with a tree. */
    private Node grassNodeWithTree;

    /** The road node with no object. */    
    private Node roadNodeWithNone;

    /** The road node with a car. */
    private Node roadNodeWithCar;

    /** The river node with no object. */
    private Node riverNodeWithNone;

    /** The river node with a log. */
    private Node riverNodeWithLog;

    /** The river node with a lily pad. */
    private Node riverNodeWithLilyPad;

    /** The goal node. */
    private Node goal;

    /**
     * A method to set up the test environment before each test method is executed.
     * Initializes all the instance variables, nodes, used in all test methods.
     * 
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     */
    @BeforeEach
    public void setUp() {
        start = new Node(Node.TileType.START, 0, 1, Node.TileObject.NONE);
        grassNodeWithNone = new Node(Node.TileType.GRASS, 1, 1, Node.TileObject.NONE);
        grassNodeWithTree = new Node(Node.TileType.GRASS, 1, 0, Node.TileObject.TREE);
        roadNodeWithNone = new Node(Node.TileType.ROAD, 2, 1, Node.TileObject.NONE);
        roadNodeWithCar = new Node(Node.TileType.ROAD, 2, 0, Node.TileObject.CAR);
        riverNodeWithNone = new Node(Node.TileType.RIVER, 3, 0, Node.TileObject.NONE);
        riverNodeWithLog = new Node(Node.TileType.RIVER, 3, 1, Node.TileObject.LOG);
        riverNodeWithLilyPad = new Node(Node.TileType.RIVER, 3, 2, Node.TileObject.LILYPAD);
        goal = new Node(Node.TileType.GOAL, 4, 2, Node.TileObject.NONE);
    }

    /**
     * A test method to verify the behavior of the Edge constructor.
     * Test cases include:
     * - Assert that the constructor initializes the edge with the correct nodes.
     * - Assert that the constructor sets the correct destination.
     * - Assert that the constructor throws a NullPointerException if either node is null.
     * - Assert that the constructor throws an IllegalArgumentException if both nodes are the same.
     * 
     * @see Edge#getA()
     * @see Edge#getB()
     * @see Edge#getDestination()
     * @see Edge#Edge(Node, Node)
     */
    @Test
    public void testConstructor() {
        Edge edge = new Edge(start, grassNodeWithNone);
        assertAll("constructor",
            () -> assertSame(start, edge.getA(), "getA returns same node"),
            () -> assertSame(grassNodeWithNone, edge.getB(), "getB returns same node"),
            () -> assertEquals("0,1->1,1", edge.getDestination(), "getDestination returns a.getID + -> b.getID"),
            () -> assertThrows(NullPointerException.class, () -> new Edge(null, start), "edge throws null is a is null"),
            () -> assertThrows(NullPointerException.class, () -> new Edge(start, null), "edge throws null if b is null"),
            () -> assertThrows(NullPointerException.class, () -> new Edge(null, null), "edge throws null if both a and b is null"),
            () -> assertThrows(IllegalArgumentException.class, () -> new Edge(start, start), "edge throws error if a and b are equal")
        );
    }

    /**
     * A test method to verify the behavior of the getWeight method.
     * Test cases include:
     * - Assert that the method returns the correct weight for each edge.
     * - Assert that the method updates the weight when the tile object of a node is changed.
     * 
     * @see Edge#Edge(Node, Node)
     * @see Edge#getWeight()
     * @see Node#setTileObject(Node.TileObject)
     */
    @Test
    public void testGetWeight() {
        assertAll("getWeight",
            () -> assertEquals(1, new Edge(start, grassNodeWithNone).getWeight(), "weight to grassNodeWithNone"),
            () -> assertEquals(1, new Edge(grassNodeWithNone, grassNodeWithTree).getWeight(), "weight to grassNodeWithTree"),
            () -> assertEquals(2, new Edge(grassNodeWithNone, roadNodeWithNone).getWeight(), "weight to roadNodeWithNone"),
            () -> assertEquals(1000, new Edge(roadNodeWithNone, roadNodeWithCar).getWeight(), "weight to roadNodeWithCar"),
            () -> assertEquals(1, new Edge(roadNodeWithNone, riverNodeWithLog).getWeight(), "weight to riverNodeWithLog"),
            () -> assertEquals(1, new Edge(riverNodeWithLog, riverNodeWithLilyPad).getWeight(), "weight to riverNodeWithLilyPad"),
            () -> assertEquals(1000, new Edge(riverNodeWithLog, riverNodeWithNone).getWeight(), "weight to riverNodeWithNone"),
            () -> assertEquals(1, new Edge(riverNodeWithLilyPad, goal).getWeight(), "weight to goal"),
            () -> assertEquals(1, new Edge(roadNodeWithCar, grassNodeWithNone).getWeight(), "a is ignored, weight is b"),
            () -> {
                roadNodeWithNone.setTileObject(Node.TileObject.CAR);
                assertEquals(1000, new Edge(grassNodeWithNone, roadNodeWithNone).getWeight(), "weight is updated when setTileObject is called");
            }
        );
    }

    /**
     * A test method to verify the behavior of the updateWeight method.
     * 
     * @see Edge#updateWeight(Node.TileObject)
     * @see Edge#getWeight()
     * @see Edge#getB()
     * @see Node#getTileObject()
     * @see Edge#Edge(Node, Node)
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     * @see Node#getCost()
     */
    @Test
    public void testUpdateWeight() {
        assertAll("updateWeight",
            () -> {
                Node road = new Node(Node.TileType.ROAD, 0, 0, Node.TileObject.NONE);
                Edge toRoad = new Edge(grassNodeWithNone, road);
                boolean updated = toRoad.updateWeight(Node.TileObject.CAR);
                assertEquals(1000, toRoad.getWeight(), "weight of road updates to 1000");
                assertTrue(updated, "updated returns true since weight is updated");
                assertEquals(Node.TileObject.CAR, toRoad.getB().getTileObject(), "node b now has a tile object of car");

                updated = toRoad.updateWeight(Node.TileObject.NONE);
                assertEquals(2, toRoad.getWeight(), "weight of road updates back to 2");
                assertTrue(updated, "updated is true because weight is updated");
                assertEquals(Node.TileObject.NONE, toRoad.getB().getTileObject(), "node b now has a tile object of NONE");

                updated = toRoad.updateWeight(Node.TileObject.LOG);
                assertEquals(2, toRoad.getWeight(), "weight is not updated with an incompatible type of LOG");
                assertFalse(updated, "updated returns false since weight did not update");
                assertEquals(Node.TileObject.NONE, toRoad.getB().getTileObject(), "node b still has a tile object of NONE");
            },
            () -> {
                Node grass = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
                Edge toGrass = new Edge(roadNodeWithNone, grass);
                boolean updated = toGrass.updateWeight(Node.TileObject.TREE);
                assertEquals(1, toGrass.getWeight(), "weight of grass updates to 1");
                assertTrue(updated, "updated returns true if weight is updated");
                assertEquals(Node.TileObject.TREE, toGrass.getB().getTileObject(), "node b has a tile object of TREE");

                updated = toGrass.updateWeight(Node.TileObject.NONE);
                assertEquals(1, toGrass.getWeight(), "weight of grass updates to 1 with NONE");
                assertTrue(updated, "updated returns true if weight is updated");
                assertEquals(Node.TileObject.NONE, toGrass.getB().getTileObject(), "node b has a tile object of NONE");

                updated = toGrass.updateWeight(Node.TileObject.CAR);
                assertEquals(1, toGrass.getWeight(), "weight should remain at 1 since CAR is an incompatible type");
                assertFalse(updated, "updated returns false since weight did not update with CAR");
                assertEquals(Node.TileObject.NONE, toGrass.getB().getTileObject(), "node b has a tile object of NONE, no change");
            },
            () -> {
                Node river = new Node(Node.TileType.RIVER, 0, 0, Node.TileObject.NONE);
                Edge toRiver = new Edge(roadNodeWithNone, river);
                boolean updated = toRiver.updateWeight(Node.TileObject.LOG);
                assertEquals(1, toRiver.getWeight(), "weight of toRiver updates to 1 with LOG");
                assertTrue(updated, "updated returns true since weight is updated successfully");
                assertEquals(Node.TileObject.LOG, toRiver.getB().getTileObject(), "node b has a tile object of LOG");

                updated = toRiver.updateWeight(Node.TileObject.LILYPAD);
                assertEquals(1, toRiver.getWeight(), "weight of toRiver updates to 1 with LILYPAD");
                assertTrue(updated, "updated returns true since weight is updated successfully");
                assertEquals(Node.TileObject.LILYPAD, toRiver.getB().getTileObject(), "node b has a tile object of LILYPAD");

                updated = toRiver.updateWeight(Node.TileObject.NONE);
                assertEquals(1000, toRiver.getWeight(), "weight of toRiver updates to 1000 with NONE");
                assertTrue(updated, "updated returns true since weight is updated successfully to NONE");
                assertEquals(Node.TileObject.NONE, toRiver.getB().getTileObject(), "node b has a tile object of NONE");

                updated = toRiver.updateWeight(Node.TileObject.CAR);
                assertEquals(1000, toRiver.getWeight(), "weight of toRiver stays at 1000 since CAR is an incompatible Node.TileObject");
                assertFalse(updated, "updated returns false since weighth is not updated");
                assertEquals(Node.TileObject.NONE, toRiver.getB().getTileObject(), "node b has a tile object of NONE, no change");
            },
            () -> {
                for (Node.TileType tileType : Node.TileType.values()) {
                    Node node = new Node(tileType, 0, 0, Node.TileObject.NONE);
                    Edge edge = new Edge(start, node);
                    edge.updateWeight(Node.TileObject.NONE);
                    assertEquals(tileType.getCost(), edge.getWeight(), "NONE on " + tileType);
                }
            },
            () -> {
                Node roadWithCar = new Node(Node.TileType.ROAD, 0, 0, Node.TileObject.CAR);
                Edge toRoadWithCar = new Edge(grassNodeWithNone, roadWithCar);
                assertThrows(NullPointerException.class, () -> toRoadWithCar.updateWeight(null), "updateWeight throws null");
                assertEquals(Node.TileObject.CAR, toRoadWithCar.getB().getTileObject(), "roadWithCar still has TileObject of CAR");
                assertEquals(1000, toRoadWithCar.getWeight(), "toRoadWithCar remains with a weight of 1000 since updateWeight failed with null");
            }
        );
    }

    /**
     * A test method to verify the behavior of edges with a shared destination.
     * 
     * @see Edge#Edge(Node, Node)
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     * @see Edge#updateWeight(Node.TileObject)
     * @see Edge#getWeight()
     * @see Node#setTileObject(Node.TileObject)
     */
    @Test
    public void testSharedDestination() {
       assertAll("sharedDestination",
            () -> {
                Node road= new Node(Node.TileType.ROAD, 0, 0, Node.TileObject.NONE);
                Edge grassToRoad = new Edge(grassNodeWithNone, road);
                Edge riverToRoad = new Edge(riverNodeWithLog, road);
                grassToRoad.updateWeight(Node.TileObject.CAR);
                assertTrue(grassToRoad.getWeight() == riverToRoad.getWeight(), "updating weight on one should update weight on other");

                Edge startToRoad = new Edge(start, road);
                road.setTileObject(Node.TileObject.NONE);
                assertEquals(2, startToRoad.getWeight(), "updating tile object of startToRoad updates weight of startToRoad");
                assertEquals(2, riverToRoad.getWeight(), "updating tile object of startToRoad updates weight of rivertoRoad");
                assertEquals(2, grassToRoad.getWeight(), "updating tile object of startToRoad updates weight of grasstoRoad");
            }
       );
    }

    /**
     * A test method to verify the behavior of the equals and hashCode methods.
     * 
     * @see Edge#equals(Object)
     * @see Edge#hashCode()
     * @see Edge#Edge(Node, Node)
     * @see Node#Node(Node.TileType, int, int, Node.TileObject)
     * @see Edge#getWeight()
     * @see Edge#updateWeight(Node.TileObject)
     */
    @Test
    public void testEqualsAndHashCode() {
        assertAll("equalsAndHashCode",
            () -> {
                Edge edge1 = new Edge(grassNodeWithNone, roadNodeWithNone);
                Edge edge2 = new Edge(grassNodeWithNone, roadNodeWithNone);
                assertTrue(edge1.equals(edge2), "two identical edges are equal");
                assertTrue(edge1.hashCode() == edge2.hashCode(), "two identical nodes have equal hash codes");
            },
            () -> {
                Edge edge1 = new Edge(start, grassNodeWithNone);
                Edge edge2 = new Edge(grassNodeWithNone, start);
                assertFalse(edge1.equals(edge2), "two edges that point to same nodes in different directions are not equal");
            },
            () -> assertFalse(new Edge(grassNodeWithNone, roadNodeWithNone).equals(null), "edge equal to null returns false"),
            () -> assertFalse(new Edge(grassNodeWithNone, roadNodeWithNone).equals("string"), "edge equal to a string returns false"),
            () -> {
                Node road = new Node(Node.TileType.ROAD, 2, 1, Node.TileObject.NONE);
                Node roadWithCar = new Node(Node.TileType.ROAD, 2, 1, Node.TileObject.CAR);
                Edge toRoad = new Edge(start, road);
                Edge toRoadWithCar = new Edge(start, roadWithCar);
                assertEquals(2, toRoad.getWeight(), "weight should be 2 since tile object is none on a road");
                assertEquals(1000, toRoadWithCar.getWeight(), "weight should be 1000 since tile object is car on a road");
                assertTrue(toRoad.equals(toRoadWithCar), "even though weights are different, they should be ignored since they have the same id");
            },
            () -> {
                Node road = new Node(Node.TileType.ROAD, 0, 1, Node.TileObject.NONE);
                Edge toRoad = new Edge(grassNodeWithNone, road);
                int hash = toRoad.hashCode();
                toRoad.updateWeight(Node.TileObject.CAR);
                assertTrue(hash == toRoad.hashCode(), "hash code is the same before and after weight is changed");
            },
            () -> {
                Set<Edge> edges = new HashSet<>();
                Edge edge = new Edge(grassNodeWithNone, roadNodeWithNone);
                edges.add(edge);
                edges.add(edge);
                assertEquals(1, edges.size(), "size of set should be 1 since both edges added are equal");
                edge.updateWeight(Node.TileObject.CAR);
                assertEquals(1, edges.size(), "set size still remains 1 even when weight is updated on the edge in the set");
            }
        );
    }

    /**
     * A test method to verify the behavior of the getters when the edge is updated.
     * 
     * @see Edge#Edge(Node, Node)
     * @see Edge#getA()
     * @see Edge#getB()
     * @see Edge#getDestination()
     * @see Edge#updateWeight(Node.TileObject)
     */
    @Test
    public void testGettersStable() {
        assertAll("gettersStable",
            () -> {
                Edge toRoad = new Edge(grassNodeWithNone, roadNodeWithNone);
                Node a = toRoad.getA();
                Node b = toRoad.getB();
                String destination = toRoad.getDestination();

                toRoad.updateWeight(Node.TileObject.CAR);

                assertSame(a, toRoad.getA(), "node a in toRoad remains unchanged when weight is updated");
                assertSame(b, toRoad.getB(), "node b in toRoad remains unchanged when weight is updated");
                assertEquals(destination, toRoad.getDestination(), "destination in toRoad remains unchanged when weight is updated");
            }
        );
    }

}