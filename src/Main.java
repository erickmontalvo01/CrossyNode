import javax.swing.*;
import java.awt.Color;

public class Main{
    public static void main(String[] args){
        //System.out.println("It works!");
        JFrame frame = new JFrame();
        frame.setSize(400, 600);
        frame.setTitle("Crossy Node");
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(Color.BLACK); 

    }
}