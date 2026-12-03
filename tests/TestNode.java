import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;

public class TestNode{
    private Node node1, node2, node3, node4, node5, node6, node7, node8, node9, nodeA, nodeB, nodeC,
    nodeD, nodeE, nodeF, nodeG, nodeH, nodeI, nodeJ, nodeK, nodeL, nodeM, nodeN, nodeO, nodeP;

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


    @Test 
    public void testTileTypeWeightsWithCompatibleObjects(){
        // Test that tiles with and without objects have proper weights at creation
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

    @Test 
    public void testIncompatibleTileObjectsSetToNone(){
        //Test that any incompatible object assignments get reassigned to NONE at creation
        createIncompatibles();
        assertAll(
            ()-> assertEquals(Node.TileObject.NONE, nodeA.getTileObject()), // GRASS w LOG
            ()-> assertEquals(Node.TileObject.NONE, nodeB.getTileObject()), // GRASS w LILYPAD
            ()-> assertEquals(Node.TileObject.NONE, nodeC.getTileObject()), // GRASS w CAR
            ()-> assertEquals(Node.TileObject.NONE, nodeD.getTileObject()), // ROAD w TREE
            ()-> assertEquals(Node.TileObject.NONE, nodeE.getTileObject()), // ROAD w LOG
            ()-> assertEquals(Node.TileObject.NONE, nodeF.getTileObject()), // ROAD w LILYPAD
            ()-> assertEquals(Node.TileObject.NONE, nodeG.getTileObject()), // RIVER w CAR
            ()-> assertEquals(Node.TileObject.NONE, nodeH.getTileObject()), // RIVER w TREE
            ()-> assertEquals(Node.TileObject.NONE, nodeI.getTileObject()), // START w TREE
            ()-> assertEquals(Node.TileObject.NONE, nodeJ.getTileObject()), // START w CAR
            ()-> assertEquals(Node.TileObject.NONE, nodeK.getTileObject()), // START w LOG
            ()-> assertEquals(Node.TileObject.NONE, nodeL.getTileObject()), // START w LILYPAD
            ()-> assertEquals(Node.TileObject.NONE, nodeM.getTileObject()), // GOAL w TREE
            ()-> assertEquals(Node.TileObject.NONE, nodeN.getTileObject()), // GOAL w CAR
            ()-> assertEquals(Node.TileObject.NONE, nodeO.getTileObject()), // GOAL w LOG
            ()-> assertEquals(Node.TileObject.NONE, nodeP.getTileObject()) // GOAL w LILYPAD

        );
    }

    @Test 
    public void testDifferentNodesNotEqual(){
        assertFalse(node1.equals(node2));
    }

    @Test 
    public void testNodeEqualsItself(){
        assertTrue(node1.equals(node1));
    }

    @Test 
    public void testNodeHashCodeEqualsItself(){
        assertTrue(node1.hashCode() == node1.hashCode());
    }

    @Test 
    public void testNodeGetters(){
        // Test that all the getter methods return the proper characteristics
        assertAll(
           ()-> assertEquals(Node.TileType.GRASS, node1.getTileType()),
           ()-> assertEquals(Node.TileObject.NONE, node1.getTileObject()),
           ()-> assertEquals(0, node1.getRow()),
           ()-> assertEquals(0, node1.getCol()) ,
           ()-> assertEquals("0,0", node1.getID()),
           ()-> assertEquals(1, node1.getCost())
        );
    }

    @Test 
    public void testSetTileObjectChangesObjectAndCost(){
        // Test that setTileObject() properly changes the object on the tile and its cost
        node3.setTileObject(Node.TileObject.CAR);
        node4.setTileObject(Node.TileObject.NONE);
        node5.setTileObject(Node.TileObject.LOG);
        node6.setTileObject(Node.TileObject.NONE);
        assertAll(
            ()-> assertEquals(Node.TileObject.CAR, node3.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, node3.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, node4.getTileObject()),
            ()-> assertEquals(2, node4.getCost()),
            ()-> assertEquals(Node.TileObject.LOG, node5.getTileObject()),
            ()-> assertEquals(1, node5.getCost()),
            ()-> assertEquals(Node.TileObject.NONE, node6.getTileObject()),
            ()-> assertEquals(Node.DEATH_COST, node6.getCost())
        );
    }

    @Test
    public void testSettingIncompatibleTileObjectLeavesUnchanged(){
        // Test that attempting to change a tile's object to an incompatible one leaves it unchanged
        assertAll(
            ()-> assertFalse(node2.setTileObject(Node.TileObject.CAR)),
            ()-> assertEquals(2, node3.getCost())
        );
        assertAll(
            ()-> assertFalse(node2.setTileObject(Node.TileObject.LOG)),
            ()-> assertEquals(2, node3.getCost())
        );
        assertAll(
            ()-> assertFalse(node2.setTileObject(Node.TileObject.LILYPAD)),
            ()-> assertEquals(2, node3.getCost())
        );
    }

    @Test 
    public void testRejectNegativeCoordinates(){
        assertAll(
            ()-> assertThrows(IllegalArgumentException.class, ()-> new Node(Node.TileType.GRASS, -1, 0, Node.TileObject.NONE)),
            ()-> assertThrows(IllegalArgumentException.class, ()-> new Node(Node.TileType.GRASS, 0, -1, Node.TileObject.NONE))
        );
    }

    @Test
    public void testChangingObjectDoesNotChangeHashCode(){
        int temp = node3.hashCode();
        node3.setTileObject(Node.TileObject.NONE);
        assertEquals(temp, node3.hashCode());
    }

    @Test 
    public void testIsBlockedReturnsProperly(){
        assertAll(
            ()-> assertTrue(node4.isDeadly()),
            ()-> assertFalse(node1.isDeadly()),
            ()-> assertTrue(node5.isDeadly())
        );
    }

    @Test 
    public void testIsDeadlyReturnsProperly(){
        assertAll(
            ()-> assertTrue(node2.isBlocked()),
            ()-> assertFalse(node1.isBlocked())
        );
    }

    @Test 
    public void testNullTileTypeOrTileObjectThrowsNull(){
        assertAll(
            ()-> assertThrows(NullPointerException.class, ()-> new Node(null, 0, 0, Node.TileObject.NONE)),
            ()-> assertThrows(NullPointerException.class, ()-> new Node(Node.TileType.GRASS, 0, 0, null))
        );
    }


// Helper Methods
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