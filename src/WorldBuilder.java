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

    /**
     * Generates a graph of nodes representing the world. 
     * It creates the first and last rows with specific tile types (START and GOAL), 
     * generates the middle rows with random tile types, and adds edges between the nodes to form a connected graph.
     * 
     * @param graph the graph to be populated with nodes and edges
     */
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

    /**
     * Generates the middle rows of the graph with random tile types (GRASS, ROAD, RIVER) and adds them to the graph.
     * The number of rows generated is determined by the total number of rows minus the first and last rows, 
     * which are reserved for the START and GOAL tiles.
     * The method ensures that the generated rows are valid by checking the remaining number of rows and adjusting the chunk size accordingly.
     * 
     * 
     * @param graph the graph to be populated with nodes representing the middle rows of the world
     */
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

    /**
     * Generates a chunk of rows in the graph with the specified tile type and adds them to the graph.
     * The chunk size determines how many consecutive rows will be created with the same tile type.
     * 
     * @param graph the graph to be populated with nodes representing the chunk of rows
     * @param chunkSize the number of consecutive rows to be created with the specified tile type
     * @param tileType the type of tile to be used for the chunk of rows (GRASS, ROAD, RIVER)
     * @param startingLevel the starting row index for the chunk of rows to be created
     */
    private static void makeChunk(Graph graph, int chunkSize, Node.TileType tileType, int startingLevel){
        for(int i=startingLevel; i<startingLevel+chunkSize; i++){
            makeRow(graph, tileType, i);
        }
    }

    /**
     * Generates a random tile type (GRASS, ROAD, RIVER) based on predefined probabilities and returns it.
     * The probabilities for each tile type are as follows:
     * - GRASS: 30%
     * - ROAD: 40%
     * - RIVER: 30%
     * 
     * @return a randomly selected tile type based on the defined probabilities
     */
    private static Node.TileType getRandomTileType(){
        int num = rand.nextInt(100)+1;
        if(num <= 30) return Node.TileType.GRASS; // 30% grass
        else if(num <= 70) return Node.TileType.ROAD; // 40% road
        else return Node.TileType.RIVER; // 30% river
    }

    /**
     * Determines the chunk size for a given tile type based on predefined ranges and returns it.
     * The chunk size represents the number of consecutive rows that will be created with the specified tile type.
     * The ranges for each tile type are as follows:
     * - GRASS: 1 to 2 rows
     * - ROAD: 1 to 5 rows
     * - RIVER: 1 to 3 rows
     * 
     * @param tileType the type of tile for which the chunk size is to be determined (GRASS, ROAD, RIVER)
     * @return the chunk size for the specified tile type
     * @throws IllegalArgumentException if the tile type is START or GOAL, as they cannot be used for chunks
     */
    private static int getChunkSize(Node.TileType tileType){
        return switch(tileType){
            case GRASS -> rand.nextInt(2)+1;
            case ROAD -> rand.nextInt(5)+1;
            case RIVER -> rand.nextInt(3)+1;
            case START, GOAL -> throw new IllegalArgumentException("Start and Goal cannot be chunks.");
        };
    }

    /**
     * Generates a row of nodes in the graph with the specified tile type and adds them to the graph.
     * Each node in the row is created with the specified tile type, level (row index ), column index, and a default tile object (NONE).
     * 
     * @param graph the graph to be populated with nodes representing the row
     * @param tileType the type of tile to be used for the row (GRASS, ROAD, RIVER)
     * @param level the row index for the row of nodes to be created
     */
    private static void makeRow(Graph graph, Node.TileType tileType, int level){
        for(int i=0; i<numCols; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

    /**
     * Generates a border row of nodes in the graph with the specified tile type and adds them to the graph.
     * The border row is created with the specified tile type in the middle column, while the other columns are filled with GRASS tiles.
     * Each node in the row is created with the specified tile type, level (row index), column index, and a default tile object (NONE).
     * 
     * @param graph the graph to be populated with nodes representing the border row
     * @param tileType the type of tile to be used for the middle column of the border row (START, GOAL)
     * @param level the row index for the border row of nodes to be created
     */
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

    /**
     * Adds edges between all nodes in the graph to create a connected structure.
     * The method iterates through the nodes in the graph and connects adjacent nodes based on their positions (rows and columns).
     * It ensures that each node is connected to its neighboring nodes, forming a grid-like structure that represents the world.
     * 
     * @param graph the graph to which edges will be added between the nodes
     */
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

    /**
     * Places tile objects (trees, cars, water objects, coins) on the world.
     * 
     * @param world the world on which to place the tile objects
     */
    public static void placeTileObjects(World world){
        plantTrees(world);
        placeCars(world);
        placeWaterObjects(world);
        placeCoins(world);
    }

    /**
     * Plants trees on the world by randomly selecting plantable tiles and placing trees on them based on a probability.
     * The method iterates through the list of plantable tiles and uses a random number generator to determine whether to plant a tree on each tile.
     * The probability of planting a tree is set to 40%, meaning that for each plantable tile, 
     * there is a 40% chance that a tree will be placed on it.
     * 
     * @param world the world on which to plant trees
     */
    private static void plantTrees(World world){
        List<Node> plantable = world.plantableTiles();
        for(Node node : plantable){
            if((rand.nextInt(100)+1)<=40){
                world.getGraph().plantTree(node.getRow(), node.getCol());
            }
        }
    }

    /**
     * Places cars on the world by randomly selecting road tiles and placing cars on them based on a probability.
     * The method iterates through the list of road tiles and uses a random number generator to determine whether to place a car on each tile.
     * The probability of placing a car is set to 20%, meaning that for each road tile, there is a 20% chance that a car will be placed on it.
     * 
     * @param world the world on which to place cars
     */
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

    /**
     * Places water objects on the world by randomly selecting water tiles and placing them based on a probability.
     * The method iterates through the list of water tiles and uses a random number generator to determine whether to place a lily pad or a log on each tile.
     * The probability of placing a lily pad is set to 50%, meaning that for each water tile, 
     * there is a 50% chance that a lily pad will be placed on it.
     * 
     * @param world the world on which to place water objects
     */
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

    /**
     * Places coins on the world by iterating through the nodes and using a random number generator to determine whether to place a coin on each node.
     * The probability of placing a coin is set to 4%, meaning that for each node, there is a 4% chance that a coin will be placed on it.
     * 
     * @param world the world on which to place coins
     */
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