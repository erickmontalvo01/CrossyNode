import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestStaticWorld{
    private World world;
    private Graph graph, smallGraph;
    private Node nodeStart;
    private Node nodeGoal;
    private List<Node> nodes;

    @BeforeEach 
    public void setUp(){
        graph = new Graph();
        makeGraph();
        smallGraph = new Graph();
        makeSmallGraph();
        nodeStart = graph.getNodeAtPosition(0,2);
        nodeGoal = graph.getNodeAtPosition(6,1);
        world = new World(graph);
    }

    @Test 
    public void testInitialization() {
        assertAll(
            ()-> assertEquals(nodeStart.getID(), world.getPlayer().getID()),
            ()-> assertEquals(0, world.getTurnCounter()),
            ()-> assertTrue(world.getPlayer().getAlive()),
            ()-> assertFalse(world.getVictory())
        );
    }

    @Test
    public void testMovement() {
        assertAll(
            ()-> {
                world.movePlayer(World.Direction.UP);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(1,2), world.getPlayerPosition());
                assertEquals(1, world.getTurnCounter());
            },
            ()-> {
                world.movePlayer(World.Direction.RIGHT);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(1,3), world.getPlayerPosition());
                assertEquals(2, world.getTurnCounter());
            },
            ()-> {
                world.movePlayer(World.Direction.UP);
                world.movePlayer(World.Direction.DOWN);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(1,3), world.getPlayerPosition());
                assertEquals(4, world.getTurnCounter());
            },
            ()-> {
                world.movePlayer(World.Direction.UP);
                world.movePlayer(World.Direction.UP);
                world.movePlayer(World.Direction.LEFT);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(3,2), world.getPlayerPosition());
                assertEquals(7, world.getTurnCounter());
            },
            ()-> {
                world.movePlayer(World.Direction.LEFT);
                world.movePlayer(World.Direction.DOWN);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(2,1), world.getPlayerPosition());
                assertEquals(9, world.getTurnCounter());
            },
            ()-> {
                world.movePlayer(World.Direction.DOWN);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(2,1), world.getPlayerPosition());
                assertEquals(9, world.getTurnCounter());
            },
            ()-> {
                world.movePlayer(World.Direction.LEFT);
                world.movePlayer(World.Direction.LEFT);
                world.movePlayer(World.Direction.LEFT);
                assertTrue(world.getPlayer().getAlive());
                assertEquals(graph.getNodeAtPosition(2,0), world.getPlayerPosition());
                assertEquals(10, world.getTurnCounter());
            }
        );
    }

    @Test 
    public void testSurvivalAndVictory() {
        assertAll(
            ()->{
                world.movePlayer(World.Direction.UP);
                assertTrue(world.getPlayer().getAlive());
                world.movePlayer(World.Direction.UP);
                assertFalse(world.getPlayer().getAlive());
            },
            ()->{
                world.movePlayer(World.Direction.RIGHT);
                world.getPlayer().setAlive(true);
                assertTrue(world.getPlayer().getAlive());
                world.movePlayer(World.Direction.UP);
                world.movePlayer(World.Direction.UP);
                assertTrue(world.getPlayer().getAlive());
                world.movePlayer(World.Direction.RIGHT);
                assertFalse(world.getPlayer().getAlive());
            },
            ()->{
                world.movePlayer(World.Direction.LEFT);
                world.getPlayer().setAlive(true);
                assertTrue(world.getPlayer().getAlive());
                world.movePlayer(World.Direction.DOWN);
                world.movePlayer(World.Direction.LEFT);
                world.movePlayer(World.Direction.LEFT);
                world.movePlayer(World.Direction.UP);
                world.movePlayer(World.Direction.UP);
                assertFalse(world.getVictory());
                world.movePlayer(World.Direction.UP);
                assertTrue(world.getVictory());
            }
        );
    }

    @Test
    public void testWorldAnalysis() {
        assertAll(
            ()->{
                World localWorld = world;
                assertTrue(localWorld.validGrid());
                assertTrue(localWorld.goalConnected(nodeStart));
                assertFalse(localWorld.goalConnected(localWorld.getGraph().getNodeAtPosition(5,4)));
                assertTrue(localWorld.canWin());
                localWorld.getGraph().placeCar(2,3);
                assertFalse(localWorld.validGrid());
                assertFalse(localWorld.goalConnected(nodeStart));
                assertTrue(localWorld.goalConnected(localWorld.getGraph().getNodeAtPosition(3,3)));
                assertFalse(localWorld.canWin());
                localWorld.getGraph().clearTileObject(2,3);
            },
            () -> {
                World localWorld = world;
                assertEquals(10, localWorld.getSafestPath(nodeStart).getKey().size());
                assertEquals(5, localWorld.plantableTiles().size());
            },
            () -> {
                World localWorld = world;
                world.plantTrees();
                assertEquals(0, localWorld.plantableTiles().size());
                assertFalse(localWorld.goalConnected(nodeStart));
                assertFalse(localWorld.validGrid());
                assertFalse(localWorld.canWin());
                assertEquals(0, localWorld.getSafestPath(nodeStart).getKey().size());
            }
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

    //Test Graph
    // 6| [    Go            ]
    // 5| [Tr, Gr, Tr, Tr, Gr]
    // 4| [Ri, Lo, Ri, Lo, Ri]
    // 3| [Ri, Li, Li, Li, Ri]
    // 2| [Ro, Ro, Cr, Ro, Cr]
    // 1| [Gr, Tr, Gr, Gr, Tr]
    // 0| [        St        ]
    //   ---------------------
    //     0,  1,  2,  3,  4

    public void makeSmallGraph(){
        Node node1 = new Node(Node.TileType.START, 0, 0, Node.TileObject.NONE);
        Node node2 = new Node(Node.TileType.GRASS, 0, 1, Node.TileObject.NONE);
        Node node3 = new Node(Node.TileType.ROAD, 1, 0, Node.TileObject.NONE);
        Node node4 = new Node(Node.TileType.GOAL, 1, 1, Node.TileObject.NONE);
        smallGraph.addNode(node1);
        smallGraph.addNode(node2);
        smallGraph.addNode(node3);
        smallGraph.addNode(node4);

        smallGraph.addEdge(node1, node2); smallGraph.addEdge(node1, node3);
        smallGraph.addEdge(node2, node4); smallGraph.addEdge(node3, node4);
    }

    //Small Graph
    // 1| [Ro  Go]
    // 0| [St  Gr]
    //    --------
    //    0    1
}