import javax.swing.SwingUtilities;

public class Main{
    public static void main(String[] args){
        //System.out.println("It works!");
        SwingUtilities.invokeLater(() -> {
            World world = WorldBuilder.createStaticWorld();
            GamePanel gamePanel = new GamePanel(world);
            new MyFrame(gamePanel);
        });
    }
}