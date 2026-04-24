package src;

import java.util.ArrayList;
import java.util.List;

public class Grid {
    private Node[][] allTheLittleBoxes;
    public final int howManyColumns;
    public final int howManyRows;
    
    public Grid(int cols, int rows) {
        this.howManyColumns = cols;
        this.howManyRows = rows;
        // This creates a large array to hold all the individual cells for the grid. Made by hassamohammed.
        // makes a big arrays to holds all the small squares
        allTheLittleBoxes = new Node[cols][rows];
        
        for(int x = 0; x < cols; x++) {
            for(int y = 0; y < rows; y++) {
                allTheLittleBoxes[x][y] = new Node(x, y);
            }
        }
    }
    
    public Node getTheBoxAt(int x, int y) {
        if (x >= 0 && x < howManyColumns && y >= 0 && y < howManyRows) {
            return allTheLittleBoxes[x][y];
        }
        return null;
    }
    
    /**
     * Finds all the adjacent cells that are touching this one.
     */
    public List<Node> getTheBoxesNextToThisOne(Node node) {
        List<Node> neighbors = new ArrayList<>();
        // List<Node> neighbors = new Vector<>(); // Vector was too slow, switched to ArrayList
        
        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int yOffset = -1; yOffset <= 1; yOffset++) {
                if (xOffset == 0 && yOffset == 0) continue;
                
                int checkX = node.gridPositionX + xOffset;
                int checkY = node.gridPositionY + yOffset;
                
                Node n = getTheBoxAt(checkX, checkY);
                if (n != null && !n.isThisABlockyWall) {
                    // A quick check to prevent pathing through the corners of diagonal walls.
                    // checks if the corners is walls so we dont phase through it
                    if (Math.abs(xOffset) == 1 && Math.abs(yOffset) == 1) {
                        Node n1 = getTheBoxAt(node.gridPositionX + xOffset, node.gridPositionY);
                        Node n2 = getTheBoxAt(node.gridPositionX, node.gridPositionY + yOffset);
                        if ((n1 != null && n1.isThisABlockyWall) || (n2 != null && n2.isThisABlockyWall)) {
                            continue;
                        }
                    }
                    neighbors.add(n);
                }
            }
        }
        return neighbors;
    }
    
    public void makeAllBoxesForgetEverything() {
        for(int x = 0; x < howManyColumns; x++) {
            for(int y = 0; y < howManyRows; y++) {
                allTheLittleBoxes[x][y].forgetEverythingAboutPathfinding();
            }
        }
    }
    
    public void destroyAllTheBlockyWalls() {
        for(int x = 0; x < howManyColumns; x++) {
            for(int y = 0; y < howManyRows; y++) {
                allTheLittleBoxes[x][y].isThisABlockyWall = false;
            }
        }
    }
}
