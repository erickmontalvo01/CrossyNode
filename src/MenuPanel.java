import javax.swing.*;

import java.awt.CardLayout;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;

public class MenuPanel extends JPanel {

    public MenuPanel() {
        CardLayout layout = new CardLayout();
        this.setLayout(layout);

        JPanel red = new JPanel();
        red.setBackground(Color.RED);

        JPanel blue = new JPanel();
        blue.setBackground(Color.BLUE);

        this.add(red, "RED");
        this.add(blue, "BLUE");

        

        this.setPreferredSize(new Dimension(400, 400));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

    }   
}