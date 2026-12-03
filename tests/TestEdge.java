import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestEdge{

    private Node start;
    private Node grassNodeWithNone;
    private Node grassNodeWithTree;
    private Node roadNodeWithNone;
    private Node roadNodeWithCar;
    private Node riverNodeWithNone;
    private Node riverNodeWithLog;
    private Node riverNodeWithLilyPad;
    private Node goal;

    @BeforeEach
    public void setUp(){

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

    @Test
    public void testGetWeight() {
        assertAll("")
    }

    @Test
    public void testUpdateWeight() {

    }

    @Test
    public void testSharedDestination() {

    }

    @Test
    public void testEqualsAndHashCode() {

    }

    @Test
    public void testGettersStable() {

    }

}