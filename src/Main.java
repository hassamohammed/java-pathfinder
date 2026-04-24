package src;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    private Grid theGrid;
    private AStarAlgorithm theSearchAlgorithm;
    private VisualizerPanel theScreenPanel;
    private Timer gameLoopTimer;
    
    public Main() {
        setTitle("A* Pathfinding Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        theGrid = new Grid(30, 20);
        theSearchAlgorithm = new AStarAlgorithm(theGrid);
        theScreenPanel = new VisualizerPanel(theGrid, theSearchAlgorithm);
        
        // Node size = 30, cols = 30, rows = 20
        theScreenPanel.setPreferredSize(new Dimension(30 * 30, 20 * 30));
        add(theScreenPanel, BorderLayout.CENTER);
        
        setupUI();
        pack();
        setLocationRelativeTo(null);
    }
    
    private void setupUI() {
        JPanel controls = new JPanel();
        controls.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] modes = {"Draw Walls", "Move Start", "Move End"};
        // This combo box lets the user choose what mouse clicks will do.
        JComboBox<String> modeCombo = new JComboBox<>(modes);
        modeCombo.addActionListener(e -> {
            theScreenPanel.currentDrawMode = modeCombo.getSelectedIndex();
        });
        
        JButton btnStart = new JButton("Start Vis");
        JButton btnInsta = new JButton("Solve Instantly");
        JButton btnReset = new JButton("Reset Path");
        JButton btnClear = new JButton("Clear Grid");
        
        // timer.setDelay(100); // 100ms was way too slow for the animation
        gameLoopTimer = new Timer(20, e -> {
            if (theSearchAlgorithm.doOneSearchStep()) {
                gameLoopTimer.stop();
                // Updates the UI state to show that the simulation has finished.
                theScreenPanel.setSimulatingRun(false);
                btnStart.setText("Start Vis");
                
                if (theSearchAlgorithm.checkIfFailed()) {
                    JOptionPane.showMessageDialog(this, "No valid path exists!", "Pathing Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
            theScreenPanel.repaint();
        });
        
        btnStart.addActionListener(e -> {
            if (gameLoopTimer.isRunning()) {
                gameLoopTimer.stop();
                btnStart.setText("Resume");
                theScreenPanel.setSimulatingRun(false);
            } else {
                if (theSearchAlgorithm.checkIfFinished()) theSearchAlgorithm.resetSearch();
                gameLoopTimer.start();
                btnStart.setText("Pause");
                theScreenPanel.setSimulatingRun(true);
            }
        });
        
        btnInsta.addActionListener(e -> {
            gameLoopTimer.stop();
            btnStart.setText("Start Vis");
            theScreenPanel.setSimulatingRun(false);
            theSearchAlgorithm.resetSearch();
            theSearchAlgorithm.solveWholePathInstantly();
            theScreenPanel.repaint();
        });
        
        btnReset.addActionListener(e -> {
            gameLoopTimer.stop();
            btnStart.setText("Start Vis");
            theScreenPanel.setSimulatingRun(false);
            theSearchAlgorithm.resetSearch();
            theScreenPanel.repaint();
        });
        
        btnClear.addActionListener(e -> {
            gameLoopTimer.stop();
            btnStart.setText("Start Vis");
            theScreenPanel.setSimulatingRun(false);
            theGrid.destroyAllTheBlockyWalls();
            theSearchAlgorithm.resetSearch();
            theScreenPanel.repaint();
        });
        
        controls.add(new JLabel("Mode:"));
        controls.add(modeCombo);
        controls.add(btnStart);
        controls.add(btnInsta);
        controls.add(btnReset);
        controls.add(btnClear);
        
        add(controls, BorderLayout.NORTH);
    }
    
    public static void main(String[] args) {
        System.out.println("made by hassamohammed");
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
