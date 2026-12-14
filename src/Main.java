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

/*
Javadoc to do list:
Gabe:
    -Node (completed)
    -TestNode (completed)
    -Graph (completed)
    -TestGraph (completed)
    -TestBFS (completed)
    -TestDijkstra (completed)
    -TestStaticWorld (completed)
    -Player (completed)

Erick:
    -Edge (completed)
    -TestEdge (completed)
    -GamePanel
    -MyFrame
    -Traversals (completed)
    -TestDFS
    -WorldBuilder

TO-DO LIST:
    1. Create Menu Frame (with buttons and options) //Erick
    2. Add idle animations for every tile and tile object. //Erick
    3. Add animations for colissions, death, and victory //Erick
    4. Make restart and victory screen much nicer //Erick
    5. Coins?
 */