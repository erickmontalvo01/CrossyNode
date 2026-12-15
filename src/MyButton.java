import java.awt.Image;

import javax.swing.*;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;
import java.io.IOException;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.FontFormatException;
import java.io.File;


public class MyButton extends JButton {

    private final int width;
    private final int height;

    private ImageIcon icon;
    private ImageIcon hoverIcon;
    private ImageIcon pressedIcon;

    private final Font buttonFont;

    public MyButton(String text, int width, int height) {
        this(text, width, height, height * 0.55f);
    }

    public MyButton(String text, int width, int height, float fontSize) {
        super(text);
        this.width = width;
        this.height = height;

        this.buttonFont = loadFont("fonts/button_font.ttf");
        this.setFont(buttonFont.deriveFont(fontSize));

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

    private ImageIcon loadIcon(String path) {
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(this.width, this.height, Image.SCALE_REPLICATE);

        return new ImageIcon(scaled);
    }

    private void loadIcons() {
        this.icon = loadIcon("images/menu/button_normal.png");
        this.hoverIcon = loadIcon("images/menu/button_hover.png");
        this.pressedIcon = loadIcon("images/menu/button_pressed.png");
    }

    private void setIcons() {
        this.setIcon(icon);
        this.setRolloverIcon(hoverIcon);
        this.setPressedIcon(pressedIcon);
    }
    
    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }
}