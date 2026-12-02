import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestNode{
    private Node node1;
    private Node node2;
    private Node node3;

    @BeforeEach 
    public void setUp(){
        node1 = new Node("grass", 0, 0, 1, false, false, false, false);
        node2 = new Node("grass", 1, 0, 1, false, false, false, false);
        node3 = new Node("grass", 2, 0, 1, false, false, false, false);
    }


}