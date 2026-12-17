import javax.swing.SwingUtilities;

/**
 * Main class that initializes the game application. It creates the necessary panels and the main frame for the game.
 * The main method is the entry point of the application and uses SwingUtilities to ensure that the GUI is created on the Event Dispatch Thread.
 * 
 * @author Erick Montalvo
 * @author Gabe Nathe
 * @version 1.0
 */
public class Main{
    /**
     * The main method that serves as the entry point of the application.
     * It initializes the panels and creates the main frame for the game.
     * 
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args){
        //System.out.println("It works!");
        SwingUtilities.invokeLater(() -> {
            //create panels
            MenuPanel menuPanel = new MenuPanel();
            InstructionsPanel instructionsPanel = new InstructionsPanel();
            CreditsPanel creditsPanel = new CreditsPanel();
            GamePanel gamePanel = new GamePanel();
            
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
    -SearchState (completed)
    -TimeAwareTraversals (completed)
    -World (completed)
    -GamePanel (completed)

Erick:
    -Edge (completed)
    -TestEdge (completed)
    -MyFrame (completed)
    -Traversals (completed)
    -WorldBuilder (completed)
    -MenuPanel (completed)
    -PausePanel (completed)
    -MyButton (completed)
    -InstructionsPanel (completed)
    -CreditsPanel (completed)
    -TestDFS (completed)
    -Main (completed)


TO-DO LIST:
    1. Create Menu Frame (with buttons and options) //Erick (DONE)
    2. Add idle animations for every tile and tile object. //Erick (DONE)
        a. Fixes are good, just make animations fit the pixleated theme better. (DONE)
    3. Add animations for colissions, death, and victory //Erick (DONE)
    4. Make restart and victory screen much nicer //Erick (DONE)
    5. JAVADOC //Team
    6. Coins //Gabe (DONE)
    7. Time aware BFS and Djikstra //Team (DONE)
    8. Make presentation
    9. Update README.md (DONE)
    10. Celebrate triumph
    11. Quick power nap (ideally over 4 hours)
    12. Study for final
    13. Take final
    14. Cry
    15. Go home
    16. Hibernate until 220 Project
 */