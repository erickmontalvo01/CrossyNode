import java.awt.Image;

import javax.swing.*;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;


public class MyButton extends JButton {

    private int width;
    private int height;

    private ImageIcon icon;
    private ImageIcon hoverIcon;
    private ImageIcon pressedIcon;

    public MyButton(String text, int width, int height) {
        super(text);
        this.width = width;
        this.height = height;

        this.setBorderPainted(false);
        this.setContentAreaFilled(false);
        this.setOpaque(false);
        this.setForeground(Color.WHITE);

        this.loadIcons();
        this.setIcons();

        this.setHorizontalTextPosition(SwingConstants.CENTER);
        this.setVerticalTextPosition(SwingConstants.CENTER);

        this.setFocusPainted(false);
        this.setRolloverEnabled(true);
        this.setMargin(new Insets(0, 0, 0, 0));
        this.setBorder(BorderFactory.createEmptyBorder());
        this.setPreferredSize(new Dimension(width, height));
        this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


    }

    public ImageIcon loadIcon(String path) {
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(this.width, this.height, Image.SCALE_REPLICATE);

        return new ImageIcon(scaled);
    }

    public void loadIcons() {
        this.icon = loadIcon("images/button_normal.png");
        this.hoverIcon = loadIcon("images/button_hover.png");
        this.pressedIcon = loadIcon("images/button_pressed.png");
    }

    public void setIcons() {
        this.setIcon(icon);
        this.setRolloverIcon(hoverIcon);
        this.setPressedIcon(pressedIcon);
    }
}