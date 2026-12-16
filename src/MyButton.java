import java.awt.Image;
import javax.swing.*;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Insets;
import java.io.IOException;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.File;

/**
 * Represents a custom button with specific styling and behavior for all buttons
 * within Crossy Node.
 * 
 * @author Erick Montalvo
 * @version 1.0
 */
public class MyButton extends JButton {
    
    /** The width of the button */
    private final int width;
    /** The height of the button */
    private final int height;

    /** The icon for the button in its normal state */
    private ImageIcon icon;
    /** The icon for the button when hovered over */
    private ImageIcon hoverIcon;
    /** The icon for the button when pressed */
    private ImageIcon pressedIcon;

    /** The font for the button text */
    private final Font buttonFont;

    /**
     * Constructs a new MyButton with the specified text, width, and height.
     * 
     * @param text the text to display on the button
     * @param width the width of the button
     * @param height the height of the button
     */
    public MyButton(String text, int width, int height) {
        this(text, width, height, height * 0.55f);
    }

    /**
     * Constructs a new MyButton with the specified text, width, height, and font size.
     * 
     * @param text the text to display on the button
     * @param width the width of the button
     * @param height the height of the button
     * @param fontSize the size of the font for the button text
     */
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

    /**
     * Loads an icon from the specified path and scales it to the button's dimensions.
     * 
     * @param path the path to the icon image
     * @return the scaled ImageIcon
     */
    private ImageIcon loadIcon(String path) {
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(this.width, this.height, Image.SCALE_REPLICATE);

        return new ImageIcon(scaled);
    }

    /**
     * Loads the icons for the button's normal, hover, and pressed states.
     */
    private void loadIcons() {
        this.icon = loadIcon("images/menu/button_normal.png");
        this.hoverIcon = loadIcon("images/menu/button_hover.png");
        this.pressedIcon = loadIcon("images/menu/button_pressed.png");
    }

    /**
     * Sets the icons for the button's normal, hover, and pressed states.
     */
    private void setIcons() {
        this.setIcon(icon);
        this.setRolloverIcon(hoverIcon);
        this.setPressedIcon(pressedIcon);
    }
    
    /**
     * Loads a font from the specified path.
     * 
     * @param path the path to the font file
     * @return the loaded Font object
     * @throws IllegalStateException if the font cannot be loaded
     */
    private Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Could not load font: " + path, e);
        }
    }
}