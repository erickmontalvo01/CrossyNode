import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

/**
 * A test suite for the node class.
 * 
 * @author Gabe Nathe
 * @version 1.0
 */
public class TestNode{
    private Node node1, node2, node3, node4, node5, node6, node7, node8, node9, nodeA, nodeB, nodeC,
    nodeD, nodeE, nodeF, nodeG, nodeH, nodeI, nodeJ, nodeK, nodeL, nodeM, nodeN, nodeO, nodeP;

    /**
     * Sets up before each test one node of every compatible tile and object combination allowed
     * by the game.
     */
    @BeforeEach 
    public void setUp(){
        node1 = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.NONE);
        node2 = new Node(Node.TileType.GRASS, 0, 1, Node.TileObject.TREE);
        node3 = new Node(Node.TileType.ROAD, 1, 0, Node.TileObject.NONE);
        node4 = new Node(Node.TileType.ROAD, 1, 1, Node.TileObject.CAR);
        node5 = new Node(Node.TileType.RIVER, 2, 0, Node.TileObject.NONE);
        node6 = new Node(Node.TileType.RIVER, 2, 1, Node.TileObject.LOG);
        node7 = new Node(Node.TileType.RIVER, 2, 2, Node.TileObject.LILYPAD);
        node8 = new Node(Node.TileType.START, 0, 2, Node.TileObject.NONE);
        node9 = new Node(Node.TileType.GOAL, 4, 0, Node.TileObject.NONE);
    }

    /**
     * Test that tiles with and without objects have proper weights at creation.
     */
    @Test 
    public void testTileTypeWeightsWithCompatibleObjects(){
        assertAll(
            ()-> assertEquals(1, node1.getCost()), // GRASS node with NONE
            ()-> assertEquals(1, node2.getCost()), // GRASS node with TREE
            ()-> assertEquals(2, node3.getCost()), // ROAD node with NONE
            ()-> assertEquals(Node.DEATH_COST, node4.getCost()), // ROAD node with CAR
            ()-> assertEquals(Node.DEATH_COST, node5.getCost()), // RIVER node with NONE
            ()-> assertEquals(1, node6.getCost()), // RIVER node with LOG
            ()-> assertEquals(1, node7.getCost()), // RIVER node with LILYPAD
            ()-> assertEquals(1, node8.getCost()), // START node with NONE
            ()-> assertEquals(1, node9.getCost()) // GOAL node with NONE
        );
    }

    /**
     * Test that any incompatible object assignments get reassigned to NONE at creation.
     */
    @Test 
    public void testIncompatibleTileObjectsSetToNone(){
        createIncompatibles();
        assertAll(
            ()-> assertEquals(Node.TileObject.NONE, nodeA.getTileObject()), // GRASS w LOG
            ()-> assertEquals(1, nodeA.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeB.getTileObject()), // GRASS w LILYPAD
            ()-> assertEquals(1, nodeB.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeC.getTileObject()), // GRASS w CAR
            ()-> assertEquals(1, nodeC.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeD.getTileObject()), // ROAD w TREE
            ()-> assertEquals(2, nodeD.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeE.getTileObject()), // ROAD w LOG
            ()-> assertEquals(2, nodeE.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeF.getTileObject()), // ROAD w LILYPAD
            ()-> assertEquals(2, nodeF.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeG.getTileObject()), // RIVER w CAR
            ()-> assertEquals(Node.DEATH_COST, nodeG.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeH.getTileObject()), // RIVER w TREE
            ()-> assertEquals(Node.DEATH_COST, nodeH.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeI.getTileObject()), // START w TREE
            ()-> assertEquals(1, nodeI.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeJ.getTileObject()), // START w CAR
            ()-> assertEquals(1, nodeJ.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeK.getTileObject()), // START w LOG
            ()-> assertEquals(1, nodeK.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeL.getTileObject()), // START w LILYPAD
            ()-> assertEquals(1, nodeL.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeM.getTileObject()), // GOAL w TREE
            ()-> assertEquals(1, nodeM.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeN.getTileObject()), // GOAL w CAR
            ()-> assertEquals(1, nodeN.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeO.getTileObject()), // GOAL w LOG
            ()-> assertEquals(1, nodeO.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, nodeP.getTileObject()), // GOAL w LILYPAD
            ()-> assertEquals(1, nodeP.getCost())
        );
    }

    /**
     * test that different nodes are not equal to each other and that a node cannot equal
     * a string, integer, or null.
     */
    @Test 
    public void testDifferentNodesNotEqual(){
        assertAll(
            ()-> assertFalse(node1.equals(node2)),
            ()-> assertFalse(node1.equals("Hello")),
            ()-> assertFalse(node1.equals(5)),
            ()-> assertFalse(node1.equals(null))
        );
    }

    /**
     * Test that a node equals itself.
     */
    @Test 
    public void testNodeEqualsItself(){
        assertTrue(node1.equals(node1));
    }

    /**
     * Test that all the getter methods return the proper characteristics.
     */
    @Test 
    public void testNodeGetters(){
        assertAll(
           ()-> assertEquals(Node.TileType.GRASS, node1.getTileType()),
           ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
           ()-> assertEquals(0, node1.getRow()),
           ()-> assertEquals(0, node1.getCol()) ,
           ()-> assertEquals("0,0", node1.getID()),
           ()-> assertEquals(1, node1.getCost())
        );
    }

    /**
     * Test that setTileObject() properly changes the object on the tile and its cost.
     */
    @Test 
    public void testSetTileObjectChangesObjectAndCost(){
        assertAll(
            ()-> assertThrows(NullPointerException.class, ()-> node1.setTileObject(null)),
            ()-> assertTrue(node3.setTileObject(Node.TileObject.CAR)),
            ()-> assertEquals(Node.TileObject.CAR, node3.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, node3.getCost()),
            ()-> assertTrue(node4.setTileObject(Node.TileObject.NONE)),
            ()-> assertEquals(Node.TileObject.NONE, node4.getTileObject()),
            ()-> assertEquals(2, node4.getCost()),
            ()-> assertTrue(node5.setTileObject(Node.TileObject.LOG)),
            ()-> assertEquals(Node.TileObject.LOG, node5.getTileObject()),
            ()-> assertEquals(1, node5.getCost()),
            ()-> assertTrue(node6.setTileObject(Node.TileObject.NONE)),
            ()-> assertEquals(Node.TileObject.NONE, node6.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, node6.getCost())
        );
    }

    /**
     * Test that attempting to change a tile's object to an incompatible one leaves it unchanged.
     */
    @Test
    public void testSettingIncompatibleTileObjectLeavesUnchanged(){
        assertAll(
            ()-> assertFalse(node2.setTileObject(Node.TileObject.CAR)),
            ()-> assertEquals(Node.TileObject.TREE, node2.getTileObject()),
            ()-> assertEquals(1, node2.getCost())
        );
        assertAll(
            ()-> assertFalse(node2.setTileObject(Node.TileObject.LOG)),
            ()-> assertEquals(Node.TileObject.TREE, node2.getTileObject()),
            ()-> assertEquals(1, node2.getCost())
        );
        assertAll(
            ()-> assertFalse(node2.setTileObject(Node.TileObject.LILYPAD)),
            ()-> assertEquals(Node.TileObject.TREE, node2.getTileObject()),
            ()-> assertEquals(1, node2.getCost())
        );
        assertAll(
            ()-> assertFalse(node3.setTileObject(Node.TileObject.TREE)),
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, node3.getCost())
        );
        assertAll(
            ()-> assertFalse(node3.setTileObject(Node.TileObject.LOG)),
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, node3.getCost())
        );
        assertAll(
            ()-> assertFalse(node3.setTileObject(Node.TileObject.LILYPAD)),
            ()-> assertEquals(Node.TileObject.NONE, node3.getTileObject()),
            ()-> assertEquals(2, node3.getCost())
        );
        assertAll(
            ()-> assertFalse(node6.setTileObject(Node.TileObject.CAR)),
            ()-> assertEquals(Node.TileObject.LOG, node6.getTileObject()),
            ()-> assertEquals(1, node6.getCost())
        );
        assertAll(
            ()-> assertFalse(node6.setTileObject(Node.TileObject.TREE)),
            ()-> assertEquals(Node.TileObject.LOG, node6.getTileObject()),
            ()-> assertEquals(1, node6.getCost())
        );
        assertAll(
            ()-> assertFalse(node5.setTileObject(Node.TileObject.CAR)),
            ()-> assertEquals(Node.TileObject.NONE, node5.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, node5.getCost())
        );
    }

    /**
     * Test that negative row and column coordinates throw an IllegalArgumentException.
     */
    @Test 
    public void testRejectNegativeCoordinates(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> new Node(Node.TileType.GRASS, -1, 0, Node.TileObject.NONE)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> new Node(Node.TileType.GRASS, 0, -1, Node.TileObject.NONE))
        );
    }

    /**
     * Test that changing the object on a node does not change the node's hashcode value.
     */
    @Test
    public void testChangingObjectDoesNotChangeHashCode(){
        Set<Node> set = new HashSet<>();
        set.add(node3);
        int temp = node3.hashCode();
        node3.setTileObject(Node.TileObject.CAR);
        assertAll(
            ()-> assertEquals(temp, node3.hashCode()),
            ()-> assertTrue(set.contains(node3))
        );
    }

    /**
     * Test that the isDeadly() method returns the proper values.
     */
    @Test 
    public void testIsDeadlyReturnsProperly(){
        assertAll(
            ()-> assertTrue(node4.isDeadly()),
            ()-> assertFalse(node1.isDeadly()),
            ()-> assertTrue(node5.isDeadly()),
            ()-> assertFalse(node6.isDeadly()),
            ()-> assertFalse(node7.isDeadly())
        );
    }

    /**
     * Test that the isBlocked() method returns the proper values.
     */
    @Test 
    public void testIsBlockedReturnsProperly(){
        assertAll(
            ()-> assertTrue(node2.isBlocked()),
            ()-> assertFalse(node1.isBlocked())
        );
    }

    /**
     * Test that a null tileType or null tileObject throws a NullPointerException.
     */
    @Test 
    public void testNullTileTypeOrTileObjectThrowsNull(){
        assertAll(
            ()-> assertThrows(NullPointerException.class, ()-> new Node(null, 0, 0, Node.TileObject.NONE)),
            ()-> assertThrows(NullPointerException.class, ()-> new Node(Node.TileType.GRASS, 0, 0, null))
        );
    }

    /**
     * Test that the isGoal() method returns the proper values.
     */
    @Test 
    public void testIsGoal(){
        assertAll(
            ()-> assertTrue(node9.isGoal()),
            ()-> assertFalse(node1.isGoal()),
            ()-> assertFalse(node3.isGoal()),
            ()-> assertFalse(node5.isGoal()),
            ()-> assertFalse(node8.isGoal())
        );
    }

    /**
     * Test that the isPlantable() method returns the proper values.
     */
    @Test
    public void testIsPlantable(){
        assertAll(
            ()-> assertTrue(node1.isPlantable()),
            ()-> assertFalse(node2.isPlantable()),
            ()-> assertFalse(node3.isPlantable()),
            ()-> assertFalse(node5.isPlantable()),
            ()-> assertFalse(node8.isPlantable()),
            ()-> assertFalse(node9.isPlantable())
        );
    }

// Helper Methods

    /**
     * Creates node instances of every incompatible combination of tileTypes and tileObjects
     */
    public void createIncompatibles(){
        nodeA = new Node(Node.TileType.GRASS, 0, 0, Node.TileObject.LOG);
        nodeB = new Node(Node.TileType.GRASS, 0, 1, Node.TileObject.LILYPAD);
        nodeC = new Node(Node.TileType.GRASS, 0, 2, Node.TileObject.CAR);
        nodeD = new Node(Node.TileType.ROAD, 1, 0, Node.TileObject.TREE);
        nodeE = new Node(Node.TileType.ROAD, 1, 1, Node.TileObject.LOG);
        nodeF = new Node(Node.TileType.ROAD,1, 2, Node.TileObject.LILYPAD);
        nodeG = new Node(Node.TileType.RIVER, 2, 0, Node.TileObject.CAR);
        nodeH = new Node(Node.TileType.RIVER, 2, 1, Node.TileObject.TREE);
        nodeI = new Node(Node.TileType.START, 3, 0, Node.TileObject.TREE);
        nodeJ = new Node(Node.TileType.START, 3, 0, Node.TileObject.CAR);
        nodeK = new Node(Node.TileType.START, 3, 0, Node.TileObject.LOG);
        nodeL = new Node(Node.TileType.START, 3, 0, Node.TileObject.LILYPAD);
        nodeM = new Node(Node.TileType.GOAL, 3, 0, Node.TileObject.TREE);
        nodeN = new Node(Node.TileType.GOAL, 3, 0, Node.TileObject.CAR);
        nodeO = new Node(Node.TileType.GOAL, 3, 0, Node.TileObject.LOG);
        nodeP = new Node(Node.TileType.GOAL, 3, 0, Node.TileObject.LILYPAD);
    }
}