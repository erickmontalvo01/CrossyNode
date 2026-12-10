import javax.swing.*;
import java.awt.Color;

public class MyFrame extends JFrame {

    public MyFrame() {
        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ImageIcon icon = new ImageIcon("chicken.png");
        this.setIconImage(icon.getImage());
        GamePanel panel = new GamePanel();
        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
    }
}