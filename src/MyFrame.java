import javax.swing.*;
import java.awt.Color;

public class MyFrame extends JFrame {

    JFrame frame;

    public MyFrame() {
        this.frame = new JFrame();
        frame.setSize(400, 600);
        frame.setTitle("Crossy Node");
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(Color.BLACK); 
    }
}