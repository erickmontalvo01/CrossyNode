public class Player {

    int row;
    int col;

    public Player() {}

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public String getID() {
        return row + "," + col;
    }


}