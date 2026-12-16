import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * This class is responsible for creating a world with a graph of nodes, where each node represents a tile in the world. 
 * The world is generated with a specified number of rows and columns, and includes various tile types such as grass, road, and river. 
 * The class also places objects like trees, cars, lilypads, logs, and coins on the tiles based on certain probabilities.
 * 
 * @author Gabe Nathe
 * @version 1.0
 */
public class WorldBuilder {

    /** The number of rows in the world. */
    private static final int numRows = 25;
    /** The number of columns in the world. */
    private static final int numCols = 9;

    /** Random number generator for creating random elements in the world. */
    private static final Random rand = new Random();

    /** 
     * Creates a new world by generating a graph of nodes, placing tile objects, and ensuring the grid is valid.
     * If the generated world is not valid, it recursively attempts to create a new world until a valid one is generated.
     * 
     * @return a valid World object
     * @see World#validGrid()
     */
    public static World createWorld(){
        Graph graph = new Graph();
        makeGraph(graph);
        World world = new World(graph, numRows, numCols);
        placeTileObjects(world);
        if(!world.validGrid()){
            return createWorld();
        }
        return world;
    }

    /**
     * Returns the number of rows in the world.
     * 
     * @return the number of rows
     */
    public static int getRows(){
        return numRows;
    }

    /**
     * Returns the number of columns in the world.
     * 
     * @return the number of columns
     */
    public static int getCols(){
        return numCols;
    }

    public static void makeGraph(Graph graph){
        //generate the first row with START in the middle
        makeBorderRow(graph, Node.TileType.START, 0);

        //generate all rows until the end
        makeRows(graph);

        //generate the last row with GOAL in the middle
        makeBorderRow(graph, Node.TileType.GOAL, numRows-1);

        //generate all edges between the nodes of the graph
        addAllGraphEdges(graph);
    }

    private static void makeRows(Graph graph){
        int rowsMade = 0;
        int chunkSize;
        Node.TileType tileType;
        int remainingRows;
        int numMiddleRows = numRows - 2;
        while(rowsMade < numMiddleRows){
            remainingRows = numMiddleRows - rowsMade;
            tileType = getRandomTileType();
            chunkSize = Math.min(getChunkSize(tileType), remainingRows);
            makeChunk(graph, chunkSize, tileType, rowsMade+1);
            rowsMade += chunkSize;
        }
    }

    private static void makeChunk(Graph graph, int chunkSize, Node.TileType tileType, int startingLevel){
        for(int i=startingLevel; i<startingLevel+chunkSize; i++){
            makeRow(graph, tileType, i);
        }
    }

    private static Node.TileType getRandomTileType(){
        int num = rand.nextInt(100)+1;
        if(num <= 30) return Node.TileType.GRASS; // 30% grass
        else if(num <= 70) return Node.TileType.ROAD; // 40% road
        else return Node.TileType.RIVER; // 30% river
    }

    private static int getChunkSize(Node.TileType tileType){
        return switch(tileType){
            case GRASS -> rand.nextInt(2)+1;
            case ROAD -> rand.nextInt(5)+1;
            case RIVER -> rand.nextInt(3)+1;
            case START, GOAL -> throw new IllegalArgumentException("Start and Goal cannot be chunks.");
        };
    }

    private static void makeRow(Graph graph, Node.TileType tileType, int level){
        for(int i=0; i<numCols; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

    private static void makeBorderRow(Graph graph, Node.TileType tileType, int level){
        int middle = Math.floorDiv(numCols, 2);
        for (int i=0; i<middle; i++){
            graph.addNode(new Node(Node.TileType.GRASS, level, i, Node.TileObject.NONE));
        }
        graph.addNode(new Node(tileType, level, middle, Node.TileObject.NONE));
        for (int i=middle+1; i<numCols; i++){
            graph.addNode(new Node(Node.TileType.GRASS, level, i, Node.TileObject.NONE));
        }
    }

    private static void addAllGraphEdges(Graph graph){
        //Make i one less than the number of columns, j one less than the number of rows
        for(int i=0; i<numCols-1; i++){
            for(int j=0; j<numRows-1; j++){
                Node node1 = graph.getNodeAtPosition(j,i); 
                Node node2 = graph.getNodeAtPosition(j+1,i);
                Node node3 = graph.getNodeAtPosition(j, i+1);
                graph.addEdge(node1, node2);
                graph.addEdge(node1, node3);
            }
        }
        // fill in the top row
        for(int i=0; i<numCols-1; i++){
            Node node1 = graph.getNodeAtPosition(numRows-1,i);
            Node node2 = graph.getNodeAtPosition(numRows-1,i+1);
            graph.addEdge(node1, node2);
        }
        // fill in the rightmost column
        for(int j=0; j<numRows-1; j++){
            Node node1 = graph.getNodeAtPosition(j, numCols-1);
            Node node2 = graph.getNodeAtPosition(j+1, numCols-1);
            graph.addEdge(node1, node2);
        }
    }

    public static void placeTileObjects(World world){
        plantTrees(world);
        placeCars(world);
        placeWaterObjects(world);
        placeCoins(world);
    }

    private static void plantTrees(World world){
        List<Node> plantable = world.plantableTiles();
        for(Node node : plantable){
            if((rand.nextInt(100)+1)<=40){
                world.getGraph().plantTree(node.getRow(), node.getCol());
            }
        }
    }

    private static void placeCars(World world){
        List<Node> roads = world.getRoadTiles();
        List<Integer> roadRows = new ArrayList<>();

        for(Node node : roads){
            if(!roadRows.contains(node.getRow())){
                roadRows.add(node.getRow());
                world.getGraph().placeCar(node.getRow(), rand.nextInt(numCols));
            }
        }

        for(Node node : roads){
            if((rand.nextInt(100)+1)<=20){
                world.getGraph().placeCar(node.getRow(), node.getCol());
            }
        }
    }

    private static void placeWaterObjects(World world){
        int lilyFrequency = rand.nextInt(3)+2;
        List<Node> waterTiles = world.getWaterTiles();
        for(Node node : waterTiles){
            if((rand.nextInt(100)+1)<=50){
                if(node.getRow() % lilyFrequency == 0){
                    world.getGraph().placeLilypad(node.getRow(), node.getCol());
                }
                else{
                    world.getGraph().placeLog(node.getRow(), node.getCol());
                }
            }
        }
    }

    private static void placeCoins(World world){
        for(Node node : world.getGraph().getNodes()){
            if(!node.isBlocked() && 
            (!node.getTileType().equals(Node.TileType.RIVER) || 
            !node.getTileObject().equals(Node.TileObject.NONE)) && 
            (rand.nextInt(100)+1) <= 4){
                node.setHasCoin(true);
            }
        }
        world.getGraph().getNodeAtPosition(0, Math.floorDiv(numCols, 2)).setHasCoin(false);
        world.getGraph().getNodeAtPosition(numRows-1, Math.floorDiv(numCols, 2)).setHasCoin(false);
    }

}