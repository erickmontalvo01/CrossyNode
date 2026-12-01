public class Edge {
    
    private final String destination;
    private int weight;

    public Edge(String destination, int weight) {
        if (destination.isBlank()) {
            throw new IllegalArgumentException("Destination cannot be blank.");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight cannot be less than or equal to zero.");
        }
        this.destination = destination;
        this.weight = weight;
    }

    public String getDestination() { 
        return this.destination; 
    }

    public int getWeight() {
        return this.weight;
    }

    public void setWeight(int weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight cannot be less than or equal to zero.");
        }
        this.weight = weight;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Edge)) {
            return false;
        }
        return this.destination.equals(((Edge) o).destination);
    }

    @Override
    public int hashCode() {
        return this.destination.hashCode();
    }

}