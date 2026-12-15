import java.util.Objects;
import java.util.Set;
import java.util.HashSet;

public class SearchState{

    private Node position;
    private Set<Node> carPositions;

    public SearchState(Node position, Set<Node> carPositions){
        this.position = position;

        this.carPositions = new HashSet<>(carPositions);
    }

    public Node getPosition(){
        return this.position;
    }

    public Set<Node> getCarPositions(){
        return new HashSet<>(this.carPositions);
    }

    @Override 
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof SearchState)) return false;

        SearchState other = (SearchState) o;

        return this.position.equals(other.position) && 
        this.carPositions.equals(other.carPositions);
    }

    @Override
    public int hashCode(){
        return Objects.hash(position, carPositions);
    }

    public boolean hasCarAt(Node node){
        return this.carPositions.contains(node);
    }
}