import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestNode{
    private Node node1;
    private Node node2;
    private Node node3;

    @BeforeEach 
    public void setUp(){
        node1 = new Node(TileType.GRASS, 0, 0, TileObject.NONE);
        node2 = new Node(GRASS, 1, 0, NONE);
        node3 = new Node(GRASS, 0, 0, NONE);
    }


    @Test 
    public void testNonPositiveCostThrowsError(){

    }


}