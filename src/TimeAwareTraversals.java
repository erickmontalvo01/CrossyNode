import java.util.Set;
import java.util.HashSet;

public class TimeAwareTraversals{

    private Set<Node> carPositions;
    private Set<Node> logPositions;
    private Graph graph;
    private int numCols = graph.getNumCols();

    public TimeAwareTraversals(Graph graph){
        this.graph = graph;
    }

    private SearchState createInitialState(Node start){
        Set<Node> cars = new HashSet<>();
        Set<Node> logs = new HashSet<>();

        for (Node node : graph.getNodes()){
            if(node.getTileObject().equals(Node.TileObject.CAR)){
                cars.add(node);
            }
            else if(node.getTileObject().equals(Node.TileObject.LOG)){
                logs.add(node);
            }
        }

        return new SearchState(start, cars, logs);
    }

    private Set<Node> simulateMoveCars(Set<Node> currentCars){
        Set<Node> nextCars = new HashSet<>();
        
        for (Node car : currentCars){
            int direction = (car.getRow() % 2 == 0) ? 1 : -1;
            int nextCol = Math.floorMod(car.getCol()+direction, numCols);
            nextCars.add(graph.getNodeAtPosition(car.getRow(), nextCol));
        }
        return nextCars;
    }

    private Set<Node> simulateMoveLogs(Set<Node> currentLogs){
        Set<Node> nextLogs = new HashSet<>();

        for(Node log : currentLogs){
            int direction = (log.getRow() % 2 == 0) ? 1 : -1;
            int nextCol = Math.floorMod(log.getCol()+direction, numCols);
            nextLogs.add(graph.getNodeAtPosition(log.getRow(), nextCol));
        }
        return nextLogs;
    }

    private boolean isSafe(Node node, SearchState state){
        Node.TileType tileType = node.getTileType();
        Node.TileObject tileObject = node.getTileObject();

        // Trees cannot be entered
        if(node.isBlocked()) return false;

        //Check river tiles
        if(tileType.equals(Node.TileType.RIVER)){
            boolean hasLog = state.hasLogAt(node);
            boolean hasLilypad = tileObject.equals(Node.TileObject.LILYPAD);

            return hasLog || hasLilypad;
        }

        //Check if a car will arrive on the tile after the player moves there
        if(tileType.equals(Node.TileType.ROAD)){
            int direction = (node.getRow() % 2 == 0) ? 1 : -1;
            int incomingCol = Math.floorMod(node.getCol()-direction, numCols);

            Node incomingPosition = graph.getNodeAtPosition(node.getRow(), incomingCol);
            return !state.hasCarAt(node);
        }
        
        return true;
    }
}