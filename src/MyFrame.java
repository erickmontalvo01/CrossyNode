import javax.swing.*;
import java.awt.Color;

public class MyFrame extends JFrame {

    public MyFrame() {
        World world = WorldBuilder.createStaticWorld();
        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        GamePanel panel = new GamePanel(world);
        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
    }

}