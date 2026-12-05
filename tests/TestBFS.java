import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestBFS{
    private Graph graph;
    private Node node1, node2, node3, node4, node5, node6, node7, node8, node9, node10;
    private List<Node> nodes;

    @BeforeEach 
    public void setUp(){
        graph = new Graph();
        makeGraph();
    }

    //Helper Methods
    public void makeRow(Node.TileType tileType, int level){
        for(int i=0; i<5; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

    public void makeGraph(){
        makeRow(Node.TileType.START, 0);
        makeRow(Node.TileType.GRASS, 1);
        makeRow(Node.TileType.ROAD, 2);
        makeRow(Node.TileType.RIVER, 3);
        makeRow(Node.TileType.RIVER, 4);
        makeRow(Node.TileType.GRASS, 5);
        makeRow(Node.TileType.GOAL, 6);
        //hardcoding tree placement
        graph.updateWeight(graph.getNodeAtPosition(1,1), Node.TileObject.TREE);
        graph.removeAllEdges(graph.getNodeAtPosition(1,1));
    }
}