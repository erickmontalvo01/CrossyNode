/**
 * Class for the player object, simply holds a location on the graph, living status, and coin count.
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
     * Constructor for the player class, initializes the player to be on row 0 and column 0,
     * begin alive, and with a coin count of 0.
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

    /**
     * Getter method for the number of coins that the player has.
     * @return an integer, the number of coins that the player has.
     */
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

    /**
     * Adds a coin to the player's coin count.
     */
    public void addCoin(){
        this.coins++;
    }

    /**
     * Resets the player's coin count to 0.
     */
    public void resetCoins(){
        this.coins = 0;
    }

    /**
     * Returns the player's current location as a string in "row,col" format.
     * @return the player's current grid coordinates.
     */
    public String getID() {
        return row + "," + col;
    }
}