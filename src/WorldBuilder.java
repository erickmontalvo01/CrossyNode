public class WorldBuilder {
    private static final int numRows = 25;
    private static final int numCols = 9;

    public static World createStaticWorld(){
        Graph graph = new Graph();
        makeGraph(graph);
        World world = new World(graph);
        return world;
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

    public static void makeGraph(Graph graph){
        //generate the first row with START in the middle
        makeBorderRow(graph, Node.TileType.START);

        //generate all rows until the end
        makeRows(graph);

        //generate the last row with GOAL in the middle
        makeBorderRow(graph, Node.TileType.GOAL);
    }

    private static void makeRows(Graph graph){
        for(int i=0; i<numRows; i++){
            makeRow(graph, getRandomTileType(), i);
        }
    }

    private static void makeRow(Graph graph, Node.TileType tileType, int level){
        for(int i=0; i<numCols; i++){
            graph.addNode(new Node(tileType, level, i, Node.TileObject.NONE));
        }
    }

    private static void makeBorderRow(Graph graph, Node.TileType tileType){
        int middle = Math.floorDiv(numCols, 2);
        for (int i=0; i<middle; i++){
            graph.addNode(new Node(Node.TileType.GRASS, 0, i, Node.TileObject.NONE));
        }
        graph.addNode(new Node(tileType, 0, middle+1, Node.TileObject.NONE));
        for (int i=middle+2; i<numCols; i++){
            graph.addNode(new Node(Node.TileType.GRASS, 0, i, Node.TileObject.NONE));
        }
    }

    private static void addAllGraphEdges(Graph graph){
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

    private static Node.TileType getRandomTileType(){
        return Node.TileType.GRASS;
    }
}