import javax.swing.*;

import java.awt.CardLayout;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;

public class MenuPanel extends JPanel {

    JButton playButton;

    public MenuPanel() {
        JLabel title = new JLabel("Crossy Node");
        this.playButton = new JButton("PLAY");
        this.setPreferredSize(new Dimension(400, 400));
        this.add(title);
        this.add(playButton);
    }

    public JButton getPlayButton() {
        return this.playButton;
    }
 
}