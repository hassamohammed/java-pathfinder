package src;

/**
 * This represents a single cell in the pathfinding grid. Made by hassamohammed.
 */
public class Node implements Comparable<Node> {
    public int gridPositionX, gridPositionY;
    
    // State flags to tell us what this cell is currently doing.
    // This tells us if the cell is an obstacle that blocks our path.
    public boolean isThisABlockyWall = false;
    // public boolean isVisited = false; // decided not to use this, keeping it in closedSet instead
    
    // Pathfinding costs for walking to this cell.
    public double costFromStartThingy = Double.MAX_VALUE; // Cost from start
    public double guessCostToEnd = 0;                // Heuristic cost to end
    
    public Node theNodeBeforeThisOne = null;
    
    public Node(int x, int y) {
        this.gridPositionX = x;
        this.gridPositionY = y;
    }
    
    public double getTotalCostMath() {
        return costFromStartThingy + guessCostToEnd;
    }
    
    public void forgetEverythingAboutPathfinding() {
        costFromStartThingy = Double.MAX_VALUE;
        guessCostToEnd = 0;
        theNodeBeforeThisOne = null;
    }

    @Override
    public int compareTo(Node other) {
        int compare = Double.compare(this.getTotalCostMath(), other.getTotalCostMath());
        // If the total costs are equal, we prioritize the one closer to the target.
        // if they is same cost then we pick the one more closers
        if (compare == 0) {
            compare = Double.compare(this.guessCostToEnd, other.guessCostToEnd);
        }
        return compare;
    }
}
