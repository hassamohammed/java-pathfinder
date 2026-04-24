package src;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;

/**
 * This class handles the A* math to find the shortest path to the target. Made by hassamohammed.
 */
public class AStarAlgorithm {
    private Grid theGrid;
    private Node theStartBox;
    private Node theEndBox;
    
    public PriorityQueue<Node> boxesToLookAt;
    public HashSet<Node> boxesWeAlreadyLookedAt;
    public List<Node> theFinalPath;
    
    private boolean isSearchFinished;
    private boolean isNoPathPossible;

    public AStarAlgorithm(Grid grid) {
        this.theGrid = grid;
        resetSearch();
    }
    
    public void setStartAndEndBoxes(Node start, Node end) {
        this.theStartBox = start;
        this.theEndBox = end;
        resetSearch();
    }
    
    public void resetSearch() {
        theGrid.makeAllBoxesForgetEverything();
        boxesToLookAt = new PriorityQueue<>();
        boxesWeAlreadyLookedAt = new HashSet<>();
        theFinalPath = new ArrayList<>();
        isSearchFinished = false;
        isNoPathPossible = false;
        
        if (theStartBox != null) {
            theStartBox.costFromStartThingy = 0;
            theStartBox.guessCostToEnd = guessCostBetweenBoxes(theStartBox, theEndBox);
            boxesToLookAt.add(theStartBox);
        }
    }
    
    /**
     * Executes one step of the A* algorithm (for visualization).
     * @return true if search is concluded (found path or impossible).
     */
    public boolean doOneSearchStep() {
        if (isSearchFinished || theStartBox == null || theEndBox == null) return true;
        
        if (boxesToLookAt.isEmpty()) {
            isNoPathPossible = true;
            isSearchFinished = true;
            return true;
        }
        
        Node current = boxesToLookAt.poll();
        boxesWeAlreadyLookedAt.add(current);
        
        // Target Found
        // We found the target, so now we trace back the path.
        if (current == theEndBox) {
            theFinalPath = makeListBackwardsForPath(theStartBox, theEndBox);
            isSearchFinished = true;
            return true;
        }
        
        for (Node neighbor : theGrid.getTheBoxesNextToThisOne(current)) {
            if (boxesWeAlreadyLookedAt.contains(neighbor)) continue;
            
            // Assume 1 for orthogonal, 1.414 for diagonal
            // double moveCost = 1.0; // old logic ignored diagonal movement cost
            double moveCost = (current.gridPositionX != neighbor.gridPositionX && current.gridPositionY != neighbor.gridPositionY) ? 1.414 : 1.0;
            double newMovementCostToNeighbor = current.costFromStartThingy + moveCost;
            
            if (newMovementCostToNeighbor < neighbor.costFromStartThingy || !boxesToLookAt.contains(neighbor)) {
                neighbor.costFromStartThingy = newMovementCostToNeighbor;
                neighbor.guessCostToEnd = guessCostBetweenBoxes(neighbor, theEndBox);
                neighbor.theNodeBeforeThisOne = current;
                
                if (!boxesToLookAt.contains(neighbor)) {
                    boxesToLookAt.add(neighbor);
                } else {
                    // Update priority queue position natively by removing and re-adding
                    boxesToLookAt.remove(neighbor);
                    boxesToLookAt.add(neighbor);
                }
            }
        }
        
        return false;
    }
    
    // Calculates Full path instantly
    public void solveWholePathInstantly() {
        while (!doOneSearchStep()) {}
    }
    
    private double guessCostBetweenBoxes(Node a, Node b) {
        if (a == null || b == null) return 0;
        // Euclidean distance
        int dx = a.gridPositionX - b.gridPositionX;
        int dy = a.gridPositionY - b.gridPositionY;
        return Math.sqrt(dx*dx + dy*dy);
    }
    
    private List<Node> makeListBackwardsForPath(Node start, Node end) {
        // Creates a list tracing backward from the end node to the start node.
        List<Node> path = new ArrayList<>();
        Node current = end;
        while (current != start && current != null) {
            path.add(current);
            current = current.theNodeBeforeThisOne;
        }
        return path;
    }

    public boolean checkIfFinished() { return isSearchFinished; }
    public boolean checkIfFailed() { return isNoPathPossible; }
}
