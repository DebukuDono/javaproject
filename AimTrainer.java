package games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class AimTrainer {
    private JFrame frame;
    private JPanel panel;
    private JButton target;
    private int clicks = 0;
    private long startTime;
    private Random random = new Random();

    // Use a static variable to track the high score across game instances
    private static double fastestTime = Double.MAX_VALUE;

    public int start() {
        frame = new JFrame("Aim Trainer");
        frame.setSize(600, 600);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        panel = new JPanel(null); // absolute positioning
        frame.add(panel);

        target = new JButton();
        target.setBackground(Color.RED);
        target.setBounds(100, 100, 50, 50);
        target.addActionListener(e -> hitTarget());
        panel.add(target);

        frame.setVisible(true);
        startTime = System.currentTimeMillis();
        return clicks;
    }

    private void hitTarget() {
        clicks++;
        if (clicks == 10) {
            long totalTime = System.currentTimeMillis() - startTime;
            double avg = totalTime / 10.0;
            
            // Check if the current average time is a new high score
            String message;
            if (avg < fastestTime) {
                fastestTime = avg;
                message = "NEW RECORD! Your average time per target: " + avg + " ms\n"
                        + "Fastest time: " + fastestTime + " ms";
            } else {
                message = "Done! Your average time per target: " + avg + " ms\n"
                        + "Fastest time: " + fastestTime + " ms";
            }
            
            JOptionPane.showMessageDialog(frame, message);
            frame.dispose();
        } else {
            int x = random.nextInt(500);
            int y = random.nextInt(500);
            target.setBounds(x, y, 50, 50);
        }
    }

	public static int getFastestTime() {
		return (int)fastestTime;
	}
}