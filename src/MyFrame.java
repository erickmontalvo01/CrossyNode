import javax.swing.*;
import java.awt.Color;

public class MyFrame extends JFrame {

    public MyFrame() {

        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.getContentPane().setBackground(Color.BLACK); 
        ImageIcon icon = new ImageIcon("chicken.png");
        this.setIconImage(icon.getImage());
        this.setLocationRelativeTo(null);

        GamePanel panel = new GamePanel();
        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
    }
}