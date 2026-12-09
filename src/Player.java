public class Player {

    private int row;
    private int col;
    private boolean alive;

    public Player() {
        this.row = 0;
        this.col = 0;
        this.alive = true;
    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public boolean getAlive() {
        return this.alive;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public String getID() {
        return row + "," + col;
    }


}