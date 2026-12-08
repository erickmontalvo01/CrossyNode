import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestDijkstra{
    private Graph graph;
    private Node nodeStart, nodeGoal;
    private Map.Entry<List<Node>, Integer> pathWithCost;

    @BeforeEach 
    public void setUp(){
        graph = new Graph();
        makeGraph();
        nodeStart = graph.getNodeAtPosition(0,2);
        nodeGoal = graph.getNodeAtPosition(6, 1);
        pathWithCost = Traversals.dijkstra(graph, nodeStart, node -> node.equals(nodeGoal));

    }
    
    @Test
    public void testDijkstra() {
        assertAll("dijkstra" 
        );
    }

    @Test 
    public void testDijkstraWithPredicate() {
        assertAll("dijkstraWithPredicate" 
        );
    }

    @Test 
    public void testDijkstraWithSmallGraphs() {
        assertAll("dijkstraWithSmallGraphs" 
        );
    }

    @Test 
    public void testDijkstraDynamic() {
        assertAll("dijkstraDynamic" 
        );
    }

    //Helper Methods
    public void makeRow(Node.TileType tileType, int level){
        for(int i=0; i<5; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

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
}