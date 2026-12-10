import javax.swing.*;
import java.awt.Color;

public class MyFrame extends JFrame {

    public MyFrame(GamePanel gamePanel) {
        this.setTitle("Crossy Node");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.add(gamePanel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setVisible(true);
    }

}