import javax.swing.SwingUtilities;
import javax.swing.*;

public class Main{
    public static void main(String[] args){
        //System.out.println("It works!");
        SwingUtilities.invokeLater(() -> {
            //create world
            World world = WorldBuilder.createStaticWorld();

            //create panels
            MenuPanel menuPanel = new MenuPanel();
            InstructionsPanel instructionsPanel = new InstructionsPanel();
            CreditsPanel creditsPanel = new CreditsPanel();
            GamePanel gamePanel = new GamePanel(world);
            
            //create main frame
            new MyFrame(menuPanel, gamePanel, instructionsPanel, creditsPanel);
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
        a. Fixes are good, just make animations fit the pixleated theme better.
    3. Add animations for colissions, death, and victory //Erick
    4. Make restart and victory screen much nicer //Erick
    5. JAVADOC //Team
    6. Coins //Gabe
    7. Time aware BFS and Djikstra //Team
    8. Make presentation
    9. Update README.md
    10. Celebrate triumph
    11. Quick power nap (ideally over 4 hours)
    12. Study for final
    13. Take final
    14. Cry
    15. Go home
    16. Hibernate until 220 Project
 */