/**
 * Class for the player object, simply holds a location on the graph and a life status.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class Player {
    private int row;
    private int col;
    private boolean alive;
    private int coins = 0;

    /**
     * Constructor for the player class, initializses the player to be on the 0,0 node and begin alive.
     */
    public Player() {
        this.row = 0;
        this.col = 0;
        this.alive = true;
    }

    /**
     * Getter method for the row coordinate of the player object.
     * @return an integer, the row coordinate of the player object.
     */
    public int getRow() {
        return this.row;
    }

    /**
     * Getter method for the column coordinate of the player object.
     * @return an integer, the column coordinate of the player object.
     */
    public int getCol() {
        return this.col;
    }

    /**
     * Getter method for the living status of the player.
     * @return a boolean, whether or not the player is alive (living = true).
     */
    public boolean getAlive() {
        return this.alive;
    }

    public int getCoins(){
        return this.coins;
    }

    /**
     * Setter method for the row coordinate of the player object.
     * @param row an integer, the value of the row coordinate that the player will be moved to.
     */
    public void setRow(int row) {
        this.row = row;
    }

    /**
     * Setter method for the column coordinat of the player object.
     * @param col an integer, the value of the column coordinate that the player will be moved to.
     */
    public void setCol(int col) {
        this.col = col;
    }

    /**
     * Setter method for the living status of the player.
     * @param alive a boolean, the status of living that the player will be changed to (false = dead).
     */
    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public void addCoin(){
        this.coins++;
    }

    public void resetCoins(){
        this.coins = 0;
    }

    /**
     * Getter method for the ID of the player (a string of their current location).
     * @return a string, their location in the form of "row,col".
     */
    public String getID() {
        return row + "," + col;
    }
}