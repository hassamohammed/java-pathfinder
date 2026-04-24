package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * This panel handles drawing the visuals for the pathfinding search. Made by hassamohammed.
 */
public class VisualizerPanel extends JPanel {
    private Grid theGrid;
    private AStarAlgorithm theSearchAlgorithm;
    private int boxSize = 30;
    
    private Node theStartBox;
    private Node theEndBox;
    
    // UI state
    private boolean isSimulatingRun = false;
    // 0 = Walls, 1 = Start, 2 = End
    public int currentDrawMode = 0; 
    
    public VisualizerPanel(Grid grid, AStarAlgorithm algorithm) {
        this.theGrid = grid;
        this.theSearchAlgorithm = algorithm;
        setBackground(Color.WHITE);
        
        // Setup initial start/end points
        // startNode = grid.getNode(0, 0); // start in top left was annoying, moved to center
        theStartBox = theGrid.getTheBoxAt(2, theGrid.howManyRows/2);
        theEndBox = theGrid.getTheBoxAt(theGrid.howManyColumns - 3, theGrid.howManyRows/2);
        theSearchAlgorithm.setStartAndEndBoxes(theStartBox, theEndBox);
        
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { handleMouse(e); }
            @Override
            public void mouseDragged(MouseEvent e) { handleMouse(e); }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }
    
    private void handleMouse(MouseEvent e) {
        // Disable drawing inputs if the animation is currently running.
        if (isSimulatingRun) return; // Disable drawing while animating
        
        int gridX = e.getX() / boxSize;
        int gridY = e.getY() / boxSize;
        Node node = theGrid.getTheBoxAt(gridX, gridY);
        if (node == null) return;
        
        // Clear any previous execution visuals if we alter the map
        // Clear any previous search visuals if the user alters the map.
        theSearchAlgorithm.resetSearch();

        if (SwingUtilities.isLeftMouseButton(e)) {
            if (currentDrawMode == 0 && node != theStartBox && node != theEndBox) {
                node.isThisABlockyWall = true;
            } else if (currentDrawMode == 1 && !node.isThisABlockyWall) {
                theStartBox = node;
                theSearchAlgorithm.setStartAndEndBoxes(theStartBox, theEndBox);
            } else if (currentDrawMode == 2 && !node.isThisABlockyWall) {
                theEndBox = node;
                theSearchAlgorithm.setStartAndEndBoxes(theStartBox, theEndBox);
            }
        } 
        else if (SwingUtilities.isRightMouseButton(e)) {
            // Right click simply erases
            node.isThisABlockyWall = false;
        }
        
        repaint();
    }

    public void setSimulatingRun(boolean s) { this.isSimulatingRun = s; }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        for (int x = 0; x < theGrid.howManyColumns; x++) {
            for (int y = 0; y < theGrid.howManyRows; y++) {
                Node n = theGrid.getTheBoxAt(x, y);
                Color c = Color.WHITE;
                
                if (n.isThisABlockyWall) {
                    c = new Color(50, 50, 50);
                } else if (n == theStartBox) {
                    c = new Color(46, 204, 113); // Green
                } else if (n == theEndBox) {
                    c = new Color(231, 76, 60);  // Red
                } else if (theSearchAlgorithm.theFinalPath != null && theSearchAlgorithm.theFinalPath.contains(n)) {
                    c = new Color(241, 196, 15); // Yellow Path
                } else if (theSearchAlgorithm.boxesWeAlreadyLookedAt != null && theSearchAlgorithm.boxesWeAlreadyLookedAt.contains(n)) {
                    c = new Color(173, 216, 230); // Light blue
                } else if (theSearchAlgorithm.boxesToLookAt != null && theSearchAlgorithm.boxesToLookAt.contains(n)) {
                    c = new Color(144, 238, 144); // Light green
                }
                
                g.setColor(c);
                g.fillRect(x * boxSize, y * boxSize, boxSize, boxSize);
                
                g.setColor(new Color(200, 200, 200));
                g.drawRect(x * boxSize, y * boxSize, boxSize, boxSize);
            }
        }
        g.setColor(Color.BLACK);
        g.drawString("Made by hassamohammed", 10, getHeight() - 10);
    }
}
