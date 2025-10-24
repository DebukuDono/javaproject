package games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class ReactionTimeGame {
    private JFrame frame;
    private JButton startButton;
    private JLabel instructionLabel;
    private long startTime;
    private static long fastestTime = Long.MAX_VALUE;

    public int start() {
        frame = new JFrame("Reaction Time Game");
        frame.setSize(400, 200);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        instructionLabel = new JLabel("Click START and wait for GREEN!", JLabel.CENTER);
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        frame.add(instructionLabel, BorderLayout.CENTER);

        startButton = new JButton("START");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        frame.add(startButton, BorderLayout.SOUTH);

        startButton.addActionListener(new StartListener());

        frame.setLocationRelativeTo(null); // This centers the window
        frame.setVisible(true);
        return 0;
    }

    public static long getFastestTime() {
        return fastestTime;
    }

    private class StartListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            startButton.setEnabled(false);
            instructionLabel.setText("Wait for GREEN...");
            frame.getContentPane().setBackground(Color.RED);

            Timer timer = new Timer(new Random().nextInt(2000) + 2000, evt -> {
                frame.getContentPane().setBackground(Color.GREEN);
                instructionLabel.setText("CLICK NOW!");
                startTime = System.currentTimeMillis();

                // Remove previous listeners to prevent multiple clicks from being registered
                for (ActionListener al : startButton.getActionListeners()) {
                    if (al instanceof ClickListener) {
                        startButton.removeActionListener(al);
                    }
                }
                
                startButton.setText("CLICK!");
                startButton.setEnabled(true);
                startButton.addActionListener(new ClickListener());
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private class ClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            long reactionTime = System.currentTimeMillis() - startTime;
            
        // Score tracking for best scores

            
            String message;
            if (reactionTime < fastestTime) {
                fastestTime = reactionTime;
                message = "NEW RECORD! Your reaction time: " + reactionTime + " ms\n"
                          + "Fastest time: " + fastestTime + " ms";
            } else {
                message = "Your reaction time: " + reactionTime + " ms\n"
                          + "Fastest time: " + fastestTime + " ms";
            }

            JOptionPane.showMessageDialog(frame, message, "Reaction Time", JOptionPane.INFORMATION_MESSAGE);
            frame.dispose(); // Closes the window after the game
        }
    }
}