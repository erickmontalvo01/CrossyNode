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

public class TimeAwareTraversals{

    private World world;
    private Graph graph;
    private int numCols; 

    public TimeAwareTraversals(World world){
        this.world = world;
        this.graph = world.getGraph();
        this.numCols = graph.getNumCols();
    }

    private boolean isLogRow(int row){
        for(int i=0; i<numCols; i++){
            if(graph.getNodeAtPosition(row, i).getTileObject().equals(Node.TileObject.LOG)){
                return true;
            }
        }
        return false;
    }

    private SearchState createInitialState(){
        Set<Node> cars = new HashSet<>();

        for (Node node : graph.getNodes()){
            if(node.getTileObject().equals(Node.TileObject.CAR)){
                cars.add(node);
            }
        }

        return new SearchState(world.getPlayerPosition(), cars);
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

    private SearchState createNextState(SearchState currentState, Node nextPosition){
        Set<Node> nextCars = simulateMoveCars(currentState.getCarPositions());
        return new SearchState(nextPosition, nextCars);
    }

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

    public List<Node> getQuickestPathAware(){
        return timeAwareBfs(createInitialState());
    }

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

    public List<Node> getSafestPathAware(){
        return dijkstraAware(createInitialState());
    }
}
