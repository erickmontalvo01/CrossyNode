import java.util.Random;
import java.util.List;
import java.util.ArrayList;

public class WorldBuilder {
    private static final int numRows = 25;
    private static final int numCols = 9;
    private static final Random rand = new Random();

    public static World createStaticWorld(){
        Graph graph = new Graph();
        makeGraph(graph);
        World world = new World(graph, numRows, numCols);
        placeTileObjects(world);
        if(!world.validGrid()){
            return createStaticWorld();
        }
        return world;
    }

    public static int getRows(){
        return numRows;
    }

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




    /*
    public static void makeGraph(Graph graph){
        graph.addNode(new Node(Node.TileType.START, 0, 2, Node.TileObject.NONE));
        makeRow(graph, Node.TileType.GRASS, 1);
        makeRow(graph, Node.TileType.ROAD, 2);
        makeRow(graph, Node.TileType.RIVER, 3);
        makeRow(graph, Node.TileType.RIVER, 4);
        makeRow(graph, Node.TileType.GRASS, 5);
        graph.addNode(new Node(Node.TileType.GOAL, 6, 1, Node.TileObject.NONE));

        graph.addEdge(graph.getNodeAtPosition(0, 2), graph.getNodeAtPosition(1,2));
        graph.addEdge(graph.getNodeAtPosition(5, 1), graph.getNodeAtPosition(6,1));

        addAllGraphEdges(graph);

        //hardcoding tree placement
        graph.plantTree(1,1); graph.plantTree(1, 4); graph.plantTree(5,3);
        graph.plantTree(5,0); graph.plantTree(5, 2);
        graph.placeCar(2,2); graph.placeCar(2,4);
        graph.placeLilypad(3,1); graph.placeLilypad(3,2); graph.placeLilypad(3,3);
        graph.placeLog(4,1); graph.placeLog(4,3);
    }
    */
}