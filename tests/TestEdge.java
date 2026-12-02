import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestEdge{
    private Edge edge1;
    private Edge edge2;
    private Edge edge3;
    private Edge edge4;
    private Node node1;
    private Node node2;
    private Node node3;

    @BeforeEach
    public void setUp(){
        node1 = new Node("grass", 0, 0, 1, false, false, false, false);
        node2 = new Node("grass", 1, 0, 1, false, false, false, false);
        node3 = new Node("grass", 2, 0, 1, false, false, false, false);
        edge1 = new Edge(node1, node2);
        edge2 = new Edge(node2, node1);
        edge3 = new Edge(node2, node3);
        edge4 = new Edge(node3, node2);
    }


    @Test
    public void testEquals(){
        assertFalse(edge1.equals(edge2));
    }

    @Test 
    public void testEqualEdgesHaveDifferentHashCode(){
        assertFalse(edge1.hashCode() == edge2.hashCode());
    }

    @Test 
    public void testSwapToAndFromNodesNotEqual(){
        Set<Edge> set = new HashSet<>();
        set.add(edge1);
        set.add(edge2);
        assertEquals(2, set.size());
    }

    @Test 
    public void testChangingEdgeWeightDoesNotChangeEdge(){
        Set<Edge> set = new HashSet<>();
        set.add(edge1);
        edge1.setWeight(5);
        assertTrue(set.contains(edge1));
    }

    @Test
    public void testNotEquals(){
        assertFalse(edge4.equals(edge3));
    }

    @Test 
    public void testChangeWeightToZeroOrNegativeThrowsError(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> edge1.setWeight(0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> edge1.setWeight(-1)),
            ()-> assertEquals(10, edge1.getWeight())
        );
    }

    @Test 
    public void testEdgeEqualsItself(){
        assertTrue(edge1.equals(edge1));
    }

    @Test 
    public void testNullDestinationThrowsNull(){
        assertThrows(NullPointerException.class, ()-> new Edge(node1, null));
    }

}