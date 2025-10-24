package games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class SequenceMemory {
    private JFrame frame;
    private JPanel panel;
    private JButton[] buttons;
    private java.util.List<Integer> sequence = new ArrayList<>();
    private int currentStep = 0;
    private Random random = new Random();

    // Static variable to track the highest successful sequence length
    private static int highestScore = 0;

    public int start() {
        frame = new JFrame("Sequence Memory");
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JLabel infoLabel = new JLabel("Watch and repeat the sequence! Highest Score: " + highestScore, JLabel.CENTER);
        frame.add(infoLabel, BorderLayout.NORTH);

        panel = new JPanel(new GridLayout(2, 2));
        buttons = new JButton[4];
        Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};

        for (int i = 0; i < 4; i++) {
            JButton btn = new JButton();
            btn.setBackground(colors[i]);
            final int index = i;
            btn.addActionListener(e -> checkInput(index));
            buttons[i] = btn;
            panel.add(btn);
        }

        frame.add(panel, BorderLayout.CENTER);

        JButton startBtn = new JButton("Start");
        startBtn.addActionListener(e -> nextRound());
        frame.add(startBtn, BorderLayout.SOUTH);

        frame.setVisible(true);
        return 0;
    }

    private void nextRound() {
        sequence.add(random.nextInt(4));
        currentStep = 0;

        Timer timer = new Timer(800, null);
        final int[] i = {0};
        timer.addActionListener(e -> {
            if (i[0] >= sequence.size()) {
                timer.stop();
                return;
            }
            flashButton(sequence.get(i[0]));
            i[0]++;
        });
        timer.start();
    }

    private void flashButton(int index) {
        Color original = buttons[index].getBackground();
        buttons[index].setBackground(Color.WHITE);
        Timer t = new Timer(300, e -> buttons[index].setBackground(original));
        t.setRepeats(false);
        t.start();
    }

    private void checkInput(int index) {
        if (index == sequence.get(currentStep)) {
            currentStep++;
            if (currentStep == sequence.size()) {
                // Correctly completed the sequence
                String message;
                if (sequence.size() > highestScore) {
                    highestScore = sequence.size();
                    message = "NEW RECORD! Sequence length: " + highestScore + "!";
                } else {
                    message = "Correct! Next round!";
                }
                JOptionPane.showMessageDialog(frame, message);
                nextRound();
            }
        } else {
            // Incorrect input
            JOptionPane.showMessageDialog(frame, "Wrong! Final sequence length: " + sequence.size() + "\nHigh Score: " + highestScore);
            frame.dispose();
        }
    }

	public static int getHighestScore() {
		return highestScore;
	}
}