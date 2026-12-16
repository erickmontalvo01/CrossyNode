import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.PriorityQueue;

/**
 * Provides graph traversal algorithms that account for simulated car movement.
 * Uses SearchState objects, which track both the player's position and the
 * positions of all cars, rather than traversing individual nodes alone.
 * 
 * @author Gabe Nathe
 * @version 1.0
 */
public class TimeAwareTraversals{

    private World world;
    private Graph graph;
    private int numCols; 

    /**
     * Constructs a TimeAwareTraversals object using the specified world.
     * Initializes the graph and number of columns from the world.
     *
     * @param world the world whose graph will be traversed.
     */
    public TimeAwareTraversals(World world){
        this.world = world;
        this.graph = world.getGraph();
        this.numCols = graph.getNumCols();
    }

    /**
     * Checks whether a particular row of river nodes in the graph has logs on it.
     * @param row an integer, the row of the graph that is to be checked for logs.
     * @return a boolean, true if a log is found on the row; false if one is not.
     */
    private boolean isLogRow(int row){
        for(int i=0; i<numCols; i++){
            if(graph.getNodeAtPosition(row, i).getTileObject().equals(Node.TileObject.LOG)){
                return true;
            }
        }
        return false;
    }

    /**
     * Creates the first SearchState object to be used in a traversal by taking the player's
     * current position and the positions of all the cars on the graph.
     * @return a SearchState object, with a node position of the player's current position and a set
     * of car positions that is the position of all the cars on the current graph.
     */
    private SearchState createInitialState(){
        Set<Node> cars = new HashSet<>();

        for (Node node : graph.getNodes()){
            if(node.getTileObject().equals(Node.TileObject.CAR)){
                cars.add(node);
            }
        }
        return new SearchState(world.getPlayerPosition(), cars);
    }

    /**
     * Simulates the movement of cars as if the player had taken a valid step, updates the carPositions
     * accordingly.
     * @param currentCars the set of the car positions before the simulated player movement.
     * @return a Set of nodes, the set of car positions after the simulated player movement, shifted
     * one tile according to their direction.
     */
    private Set<Node> simulateMoveCars(Set<Node> currentCars){
        Set<Node> nextCars = new HashSet<>();
        
        for (Node car : currentCars){
            int direction = (car.getRow() % 2 == 0) ? 1 : -1;
            int nextCol = Math.floorMod(car.getCol()+direction, numCols);
            nextCars.add(graph.getNodeAtPosition(car.getRow(), nextCol));
        }
        return nextCars;
    }

    /**
     * Checks whether moving to a node from a particular SearchState is safe.
     * Rejects blocked nodes, unsafe river tiles, and road tiles that a car
     * will occupy after the next simulated car movement. All positions in
     * log rows are treated as eventually safe because logs move continuously.
     *
     * @param node the node the player is considering moving to.
     * @param state the player's current SearchState.
     * @return true if the player can safely move to the specified node; false otherwise.
     */
    private boolean isSafe(Node node, SearchState state){
        Node.TileType tileType = node.getTileType();
        Node.TileObject tileObject = node.getTileObject();

        // Trees cannot be entered
        if(node.isBlocked()) return false;

        //Check river tiles
        if(tileType.equals(Node.TileType.RIVER)){
            if(isLogRow(node.getRow())){
                return true;
            }
            return tileObject.equals(Node.TileObject.LILYPAD);
        }

        //Check if a car will arrive on the tile after the player moves there
        if(tileType.equals(Node.TileType.ROAD)){
            int direction = (node.getRow() % 2 == 0) ? 1 : -1;
            int incomingCol = Math.floorMod(node.getCol()-direction, numCols);

            Node incomingPosition = graph.getNodeAtPosition(node.getRow(), incomingCol);
            return !state.hasCarAt(incomingPosition);
        }
        return true;
    }

    /**
     * Creates a new SearchState with the specified player position and simulated
     * car positions after the player's next movement.
     *
     * @param currentState the SearchState from which the next state is created.
     * @param nextPosition the node the player will move to.
     * @return a new SearchState containing the updated player and car positions.
     */
    private SearchState createNextState(SearchState currentState, Node nextPosition){
        Set<Node> nextCars = simulateMoveCars(currentState.getCarPositions());
        return new SearchState(nextPosition, nextCars);
    }

    /**
     * Returns all safe neighboring states reachable from the current SearchState
     * in one player movement.
     *
     * @param currentState the player's current SearchState.
     * @return a set containing all safe neighboring SearchStates.
     */
    private Set<SearchState> getNeighborStates(SearchState currentState){
        Set<SearchState> neighborStates = new HashSet<>();
        Node currentPosition = currentState.getPosition();

        for(Node neighbor : graph.getNeighbors(currentPosition)){
            if(isSafe(neighbor, currentState)){
                neighborStates.add(createNextState(currentState, neighbor));
            }
        }
        return neighborStates;
    }

    /**
     * Performs time-aware Breadth-First Search using SearchStates to account
     * for simulated car movement. Returns the path requiring the fewest
     * player movements from the starting state to the goal.
     *
     * @param startState the SearchState from which the traversal begins.
     * @return a list of nodes representing the shortest path to the goal, or an empty list if
     * no safe path exists.
     */
    private List<Node> timeAwareBfs(SearchState startState){
        Set<SearchState> visited = new HashSet<>();
        Queue<SearchState> queue = new ArrayDeque<>();
        Map<SearchState, SearchState> predecessors = new HashMap<>();

        predecessors.put(startState, null);
        queue.offer(startState);
        visited.add(startState);

        while(!queue.isEmpty()){
            SearchState curr = queue.poll();
            if(curr.getPosition().equals(graph.getGoal())){
                List<Node> path = new ArrayList<>();
                while(curr!=null){
                    path.add(curr.getPosition());
                    curr = predecessors.get(curr);
                }
                Collections.reverse(path);
                return path;
            }
            for(SearchState neighbor : getNeighborStates(curr)){
                if(visited.contains(neighbor)){
                    continue;
                }
                queue.offer(neighbor);
                visited.add(neighbor);
                predecessors.put(neighbor, curr);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Calculates the path requiring the fewest player movements from the
     * player's current position to the goal using time-aware BFS.
     *
     * @return a list of nodes representing the shortest path, or an empty
     * list if no safe path exists.
     */
    public List<Node> getQuickestPathAware(){
        return timeAwareBfs(createInitialState());
    }

    /**
     * Calculates the traversal cost of a SearchState based on its player
     * position and simulated car positions. Log rows are assigned the log
     * cost regardless of individual log positions.
     *
     * @param state the SearchState whose traversal cost is calculated.
     * @return the calculated traversal cost.
     */
    private int getCost(SearchState state){
        Node node = state.getPosition();
        Node.TileType tileType = node.getTileType();
        Node.TileObject tileObject = node.getTileObject();

        if(tileType.equals(Node.TileType.ROAD)){
            if(state.hasCarAt(node)){
                return Node.DEATH_COST;
            }
            return Node.TileType.ROAD.getCost();
        }

        if(tileType.equals(Node.TileType.RIVER)){
            if(isLogRow(node.getRow())){
                return Node.TileObject.LOG.getCost();
            }
            return (tileObject.equals(Node.TileObject.LILYPAD)) ? 1 : Node.DEATH_COST;
        }
        return tileType.getCost();
    }

    /**
     * Performs Dijkstra's algorithm using SearchStates to account for simulated
     * car movement. Returns the least-cost path from the starting state to the
     * goal node.
     *
     * @param startState the SearchState from which the traversal begins.
     * @return a list of nodes representing the least-cost path to the goal,
     * or an empty list if no safe path exists.
     */
    private List<Node> dijkstraAware(SearchState startState){
        Queue<Map.Entry<SearchState, Integer>> unsettled = 
        new PriorityQueue<>((entry1, entry2) -> Integer.compare(entry1.getValue(), entry2.getValue()));
        Set<SearchState> settled = new HashSet<>();
        Map<SearchState, Integer> distance = new HashMap<>();
        Map<SearchState, SearchState> prev = new HashMap<>();

        unsettled.add(Map.entry(startState, 0));
        distance.put(startState, 0);
        prev.put(startState, null);

        while(!unsettled.isEmpty()){
            Map.Entry<SearchState, Integer> curr = unsettled.poll();
            if(curr.getValue() > distance.get(curr.getKey())){
                continue;
            }
            settled.add(curr.getKey());
            if(curr.getKey().getPosition().equals(graph.getGoal())){
                List<Node> path = new ArrayList<>();
                SearchState state = curr.getKey();
                while(state != null){
                    path.add(state.getPosition());
                    state = prev.get(state);
                }
                Collections.reverse(path);
                return path;
            }
            for(SearchState neighborState : getNeighborStates(curr.getKey())){
                if(!settled.contains(neighborState)){
                    Integer nextDistance = distance.get(curr.getKey()) + getCost(neighborState);
                    Integer oldDistance = distance.get(neighborState);
                    if(oldDistance == null || nextDistance < oldDistance){
                        distance.put(neighborState, nextDistance);
                        unsettled.offer(Map.entry(neighborState, nextDistance));
                        prev.put(neighborState, curr.getKey());
                    }
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Calculates the least-cost path from the player's current position
     * to the goal using time-aware Dijkstra's algorithm.
     *
     * @return a list of nodes representing the least-cost path, or an empty
     * list if no safe path exists.
     */
    public List<Node> getSafestPathAware(){
        return dijkstraAware(createInitialState());
    }
}
