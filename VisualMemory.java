package games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class VisualMemory {
    private JFrame frame;
    private JPanel gridPanel;
    private JButton[][] grid;
    private java.util.List<Point> highlighted = new ArrayList<>();
    private int gridSize = 4; // start with 4x4
    private int round = 1;
    private Random random = new Random();

    // Static variable to track the highest successful round
    private static int highestScore = 0;

    public int start() {
        frame = new JFrame("Visual Memory");
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Add a label to display the current high score
        JLabel scoreLabel = new JLabel("Highest Score: " + highestScore, JLabel.CENTER);
        frame.add(scoreLabel, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(gridSize, gridSize));
        grid = new JButton[gridSize][gridSize];

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                JButton btn = new JButton();
                btn.setBackground(Color.LIGHT_GRAY);
                final int x = i, y = j;
                btn.addActionListener(e -> checkSelection(x, y, btn));
                grid[i][j] = btn;
                gridPanel.add(btn);
            }
        }

        frame.add(gridPanel, BorderLayout.CENTER);
        frame.setVisible(true);

        showPattern();
        return 0;
    }

    private void showPattern() {
        highlighted.clear();
        for (int i = 0; i < round + 2; i++) {
            int x = random.nextInt(gridSize);
            int y = random.nextInt(gridSize);
            Point newPoint = new Point(x, y);
            
            // Prevent duplicate highlighted squares
            if (!highlighted.contains(newPoint)) {
                highlighted.add(newPoint);
                grid[x][y].setBackground(Color.YELLOW);
            } else {
                i--; // Decrement counter to ensure correct number of squares
            }
        }

        Timer t = new Timer(1000, e -> {
            for (Point p : highlighted) {
                grid[p.x][p.y].setBackground(Color.LIGHT_GRAY);
            }
        });
        t.setRepeats(false);
        t.start();
    }

    private void checkSelection(int x, int y, JButton btn) {
        Point p = new Point(x, y);
        if (highlighted.contains(p)) {
            btn.setBackground(Color.GREEN);
            highlighted.remove(p);
            if (highlighted.isEmpty()) {
                round++;
                // Check for new high score
                String message;
                if (round > highestScore) {
                    highestScore = round;
                    message = "NEW RECORD! You reached round: " + round;
                } else {
                    message = "Good! Next round.";
                }
                JOptionPane.showMessageDialog(frame, message);
                resetGrid();
                showPattern();
            }
        } else {
            btn.setBackground(Color.RED);
            
            // Display final score and high score
            String finalMessage = "Wrong! Your final score: " + (round - 1) + "\n"
                                 + "Highest Score: " + highestScore;
            
            JOptionPane.showMessageDialog(frame, finalMessage);
            frame.dispose();
        }
    }

    private void resetGrid() {
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                grid[i][j].setBackground(Color.LIGHT_GRAY);
            }
        }
    }

	public static int getHighestScore() {
		return highestScore;
	}
}