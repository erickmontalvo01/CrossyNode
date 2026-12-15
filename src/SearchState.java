import java.util.Objects;
import java.util.Set;
import java.util.HashSet;

public class SearchState{

    private Node position;
    private Set<Node> carPositions;
    private Set<Node> logPositions;

    public SearchState(Node position, Set<Node> carPositions, Set<Node> logPositions){
        this.position = position;

        this.carPositions = new HashSet<>(carPositions);
        this.logPositions = new HashSet<>(logPositions);
    }

    public Node getPosition(){
        return this.position;
    }

    public Set<Node> getCarPositions(){
        return new HashSet<>(this.carPositions);
    }

    public Set<Node> getLogPositions(){
        return new HashSet<>(this.logPositions);
    }

    @Override 
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof SearchState)) return false;

        SearchState other = (SearchState) o;

        return this.position.equals(other.position) && 
        this.carPositions.equals(other.carPositions) &&
        this.logPositions.equals(other.logPositions);
    }

    @Override
    public int hashCode(){
        return Objects.hash(position, carPositions, logPositions);
    }

    public boolean hasCarAt(Node node){
        return this.carPositions.contains(node);
    }

    public boolean hasLogAt(Node node){
        return this.carPositions.contains(node);
    }
}