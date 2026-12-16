import java.util.Objects;
import java.util.Set;
import java.util.HashSet;


/**
 * Represents a state in a time-aware graph traversal. Each SearchState stores
 * the player's current node position and the positions of all cars on the map.
 * This allows traversals to account for changing car positions between turns.
 * 
 * @author Gabe Nathe
 * @version 1.0
 */
public class SearchState{

    private Node position;
    private Set<Node> carPositions;

    /**
     * Constructs a SearchState with the specified player position and car positions.
     * A copy of the car-position set is stored to prevent external modifications.
     *
     * @param position the player's current node position.
     * @param carPositions the set of nodes currently occupied by cars.
     */
    public SearchState(Node position, Set<Node> carPositions){
        this.position = position;
        this.carPositions = new HashSet<>(carPositions);
    }

    /**
     * Getter method for the Node object that is the SearchState's position.
     * @return a Node object, the position of the SearchState.
     */
    public Node getPosition(){
        return this.position;
    }

    /**
     * Returns a copy of the set of nodes currently occupied by cars.
     *
     * @return a copy of the car-position set.
     */
    public Set<Node> getCarPositions(){
        return new HashSet<>(this.carPositions);
    }

    /**
     * Compares this SearchState with another object for equality. Two SearchStates
     * are equal if they have the same player position and identical sets of car
     * positions.
     *
     * @param o the object to compare with this SearchState.
     * @return true if the objects represent the same player and car positions; false otherwise.
     * @see Object#equals(Object)
     */
    @Override 
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof SearchState)) return false;

        SearchState other = (SearchState) o;

        return this.position.equals(other.position) && 
        this.carPositions.equals(other.carPositions);
    }

    /**
     * Computes a hash code based on the player's position and the set of car positions.
     *
     * @return the hash code for this SearchState.
     * @see Object#hashCode()
     */
    @Override
    public int hashCode(){
        return Objects.hash(position, carPositions);
    }

    /**
     * Checks whether a car occupies the specified node.
     *
     * @param node the node to check for a car.
     * @return true if a car occupies the node; false otherwise.
     */
    public boolean hasCarAt(Node node){
        return this.carPositions.contains(node);
    }
}