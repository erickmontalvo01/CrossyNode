import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestEdge{
    private Edge edge1;
    private Edge edge2;
    private Edge edge3;

    @BeforeEach
    public void setUp(){
        edge1 = new Edge("default", 10);
        edge2 = new Edge("default", 10);
        edge3 = new Edge("not default", 10);
    }


    @Test
    public void testEquals(){
        assertEquals(edge1, edge2);
    }

    @Test 
    public void testEqualEdgesHaveSameHashCode(){
        assertEquals(edge1.hashCode(), edge2.hashCode());
    }

    @Test 
    public void testAddingEqualEdgeToHashSetDoesNothing(){
        Set<Edge> set = new HashSet<>();
        set.add(edge1);
        set.add(edge2);
        assertEquals(1, set.size());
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
        assertFalse(edge1.equals(edge3));
    }

    @Test 
    public void testZeroAndNegativeWeight(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> new Edge("default", 0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> new Edge("default", -1))
        );
    }

    @Test 
    public void testEmptyDestination(){
        assertThrows(IllegalArgumentException.class, ()-> new Edge(" ", 10));
    }

    @Test 
    public void testChangeWeightToZeroOrNegativeThrowsError(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> edge1.setWeight(0)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> edge1.setWeight(-1)),
            ()-> assertEquals(10, edge1.getWeight())
        );
    }

}