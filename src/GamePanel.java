import javax.swing.*;
import java.awt.Dimension;;

public class GamePanel extends JPanel {

    private World world;
    private final int ROWS = 160;
    private final int COLS = 100;
    private final int tileSize = 5;
    private final int panelWidth = tileSize * COLS;
    private final int panelLength = tileSize * ROWS;

    public GamePanel() {
        this.setPreferredSize(new Dimension(panelWidth, panelLength));
    }
}