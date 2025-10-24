import auth.UserAuth;
import db.Database;
import games.ReactionTimeGame;
import games.SequenceMemory;
import games.AimTrainer;
import games.VisualMemory;

import javax.swing.Timer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class updated_main_ui {
    private static UserAuth auth = new UserAuth();
    private static JFrame frame;
    private static final Color PRIMARY_COLOR = new Color(52, 73, 94);
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113);
    private static final Color ACCENT_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(updated_main_ui ::showAuthMenu);
    }
    private static void showAuthMenu() {
        frame = new JFrame("Reflux - Human Reaction Testing");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 700);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, PRIMARY_COLOR,
                    0, getHeight(), new Color(41, 128, 185)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());

        JPanel headerPanel = createAuthHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = createAuthContentPanel();
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private static JPanel createAuthHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel logoLabel = new JLabel("⚡", JLabel.CENTER);
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Reflux", JLabel.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Human Reaction Testing App", JLabel.CENTER);
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(new Color(220, 220, 220));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createVerticalStrut(20));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(subtitleLabel);

        return headerPanel;
    }

    private static JPanel createAuthContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 60, 80, 60));
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JPanel welcomeCard = createCard();
        welcomeCard.setLayout(new BoxLayout(welcomeCard, BoxLayout.Y_AXIS));
        welcomeCard.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        welcomeCard.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JLabel welcomeText = new JLabel("Welcome Back!", JLabel.CENTER);
        welcomeText.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeText.setForeground(PRIMARY_COLOR);
        welcomeText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instructionText = new JLabel("Choose an option to get started", JLabel.CENTER);
        instructionText.setFont(SUBTITLE_FONT);
        instructionText.setForeground(new Color(108, 117, 125));
        instructionText.setAlignmentX(Component.CENTER_ALIGNMENT);

        welcomeCard.add(welcomeText);
        welcomeCard.add(Box.createVerticalStrut(10));
        welcomeCard.add(instructionText);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        JButton loginBtn = createStyledButton("Login", SECONDARY_COLOR);
        JButton registerBtn = createStyledButton("Register", PRIMARY_COLOR);

        loginBtn.addActionListener(e -> {
            if (auth.login()) {
                frame.dispose();
                showMainMenu();
            } else {
                showStyledMessage("Login Failed", "Invalid credentials. Please try again.", JOptionPane.ERROR_MESSAGE);
            }
        });

        registerBtn.addActionListener(e -> {
            auth.register();
            if (auth.login()) {
                frame.dispose();
                showMainMenu();
            } else {
                showStyledMessage("Registration Complete", "Please login with your new credentials!", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        buttonPanel.add(Box.createVerticalStrut(30));
        buttonPanel.add(loginBtn);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(registerBtn);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(welcomeCard);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(buttonPanel);

        return contentPanel;
    }

    private static void showMainMenu() {
        JFrame menuFrame = new JFrame("Reflux - Dashboard");
        menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menuFrame.setSize(800, 600);
        menuFrame.setResizable(false);
        menuFrame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, BACKGROUND_COLOR,
                    0, getHeight(), new Color(236, 240, 241)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());

        JPanel headerPanel = createMainHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = createMainContentPanel(menuFrame);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        menuFrame.add(mainPanel);
        menuFrame.setVisible(true);
    }

    private static JPanel createMainHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setOpaque(false);

        JLabel appIcon = new JLabel("⚡");
        appIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        appIcon.setForeground(PRIMARY_COLOR);

        JLabel appName = new JLabel("Reflux Dashboard");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        appName.setForeground(PRIMARY_COLOR);

        leftPanel.add(appIcon);
        leftPanel.add(appName);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);

        JLabel userGreeting = new JLabel("Hello, " + auth.getUsername() + "!");
        userGreeting.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userGreeting.setForeground(new Color(108, 117, 125));

        rightPanel.add(userGreeting);

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private static JPanel createMainContentPanel(JFrame parentFrame) {
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));
        contentPanel.setLayout(new GridLayout(2, 2, 30, 30));

        JPanel gamesCard = createMenuCard(
            "🎮", "Games", 
            "Test your reflexes with reaction games",
            SECONDARY_COLOR,
            e -> {
                parentFrame.dispose();
                showGameMenu();
            }
        );

        JPanel profileCard = createMenuCard(
            "👨🏻‍💻", "Profile", 
            "View your statistics and track your progress",
            new Color(52, 152, 219),
            e -> new EnhancedProfile(auth.getUsername())
        );

        JPanel logoutCard = createMenuCard(
            "🚪", "Logout", 
            "Sign out of your account safely",
            ACCENT_COLOR,
            e -> {
                int result = JOptionPane.showConfirmDialog(
                    parentFrame,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );
                if (result == JOptionPane.YES_OPTION) {
                    parentFrame.dispose();
                    showAuthMenu();
                }
            }
        );

        JPanel statsCard = createStatsPreviewCard();

        contentPanel.add(gamesCard);
        contentPanel.add(profileCard);
        contentPanel.add(statsCard);
        contentPanel.add(logoutCard);

        return contentPanel;
    }

    private static JPanel createMenuCard(String icon, String title, String description, 
                                       Color color, java.awt.event.ActionListener action) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout());
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_COLOR);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(null);
            }
        });

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel iconLabel = new JLabel(icon, JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>", JLabel.CENTER);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(new Color(108, 117, 125));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(iconLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(descLabel);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private static JPanel createStatsPreviewCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

        JLabel iconLabel = new JLabel("📊");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JLabel titleLabel = new JLabel("Quick Stats");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(155, 89, 182));

        headerPanel.add(iconLabel);
        headerPanel.add(Box.createHorizontalStrut(10));
        headerPanel.add(titleLabel);

        JPanel statsPanel = new JPanel();
        statsPanel.setOpaque(false);
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JLabel reactionLabel = new JLabel("⚡ Reaction: Loading...");
        JLabel sequenceLabel = new JLabel("🧠 Sequence: Loading...");
        JLabel aimLabel = new JLabel("🎯 Aim: Loading...");
        JLabel visualLabel = new JLabel("👁️ Visual: Loading...");

        Font statsFont = new Font("Segoe UI", Font.PLAIN, 12);
        reactionLabel.setFont(statsFont);
        sequenceLabel.setFont(statsFont);
        aimLabel.setFont(statsFont);
        visualLabel.setFont(statsFont);

        statsPanel.add(reactionLabel);
        statsPanel.add(Box.createVerticalStrut(5));
        statsPanel.add(sequenceLabel);
        statsPanel.add(Box.createVerticalStrut(5));
        statsPanel.add(aimLabel);
        statsPanel.add(Box.createVerticalStrut(5));
        statsPanel.add(visualLabel);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(statsPanel, BorderLayout.CENTER);

        // Update stats immediately and then every 2 seconds
        updateStatsPreview(reactionLabel, sequenceLabel, aimLabel, visualLabel);
        Timer statsTimer = new Timer(2000, e -> updateStatsPreview(reactionLabel, sequenceLabel, aimLabel, visualLabel));
        statsTimer.start();

        return card;
    }

    private static void updateStatsPreview(JLabel reactionLabel, JLabel sequenceLabel, 
                                         JLabel aimLabel, JLabel visualLabel) {
        SwingUtilities.invokeLater(() -> {
            Database.UserGameStats stats = Database.getAllStats(auth.getUsername());
            
            reactionLabel.setText("⚡ Reaction: " + (stats.reactionTimeMs > 0 ? stats.reactionTimeMs + " ms" : "Not played"));
            sequenceLabel.setText("🟦 Sequence: " + (stats.sequenceLevel > 0 ? "Level " + stats.sequenceLevel : "Not played"));
            aimLabel.setText("🹠Aim: " + (stats.aimTrainerMs > 0 ? stats.aimTrainerMs + " ms" : "Not played"));
            visualLabel.setText("👁️ Visual: " + (stats.visualLevel > 0 ? "Level " + stats.visualLevel : "Not played"));
        });
    }

    private static void showGameMenu() {
        JFrame gameFrame = new JFrame("Reflux - Game Selection");
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setSize(700, 600);
        gameFrame.setResizable(false);
        gameFrame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, BACKGROUND_COLOR,
                    0, getHeight(), new Color(236, 240, 241)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JLabel title = new JLabel("Choose Your Challenge", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(PRIMARY_COLOR);

        headerPanel.add(title);

        JPanel gamesPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        gamesPanel.setOpaque(false);
        gamesPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));

        JPanel reactionCard = createGameCard("⚡", "Reaction Time", 
            "Test how quickly you can react", 
            new Color(231, 76, 60),
            e -> {
                gameFrame.setVisible(false);
                new ReactionTimeGame().start();
                // Record the score after game ends
                long score = ReactionTimeGame.getFastestTime();
                if (score != Long.MAX_VALUE) {
                    Database.recordGameSession(auth.getUsername(), 
                        Database.REACTION_TIME_GAME, (int)score, score);
                }
                gameFrame.setVisible(true);
            });

        JPanel sequenceCard = createGameCard("🧠", "Sequence Memory", 
            "Remember the sequence and repeat it", 
            new Color(155, 89, 182),
            e -> {
                gameFrame.setVisible(false);
                new SequenceMemory().start();
                int score = SequenceMemory.getHighestScore();
                if (score > 0) {
                    Database.recordGameSession(auth.getUsername(), 
                        Database.SEQUENCE_MEMORY_GAME, score, 0);
                }
                gameFrame.setVisible(true);
            });

        JPanel aimCard = createGameCard("🎯", "Aim Trainer", 
            "Click the targets as fast as possible", 
            new Color(52, 152, 219),
            e -> {
                gameFrame.setVisible(false);
                new AimTrainer().start();
                double score = AimTrainer.getFastestTime();
                if (score != Double.MAX_VALUE) {
                    Database.recordGameSession(auth.getUsername(), 
                        Database.AIM_TRAINER_GAME, (int)score, (long)score);
                }
                gameFrame.setVisible(true);
            });

        JPanel visualCard = createGameCard("👁️", "Visual Memory", 
            "Remember the positions of the squares", 
            new Color(46, 204, 113),
            e -> {
                gameFrame.setVisible(false);
                new VisualMemory().start();
                int score = VisualMemory.getHighestScore();
                if (score > 0) {
                    Database.recordGameSession(auth.getUsername(), 
                        Database.VISUAL_MEMORY_GAME, score, 0);
                }
                gameFrame.setVisible(true);
            });

        gamesPanel.add(reactionCard);
        gamesPanel.add(sequenceCard);
        gamesPanel.add(aimCard);
        gamesPanel.add(visualCard);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton backBtn = createStyledButton("← Back to Menu", new Color(108, 117, 125));
        backBtn.addActionListener(e -> {
            gameFrame.dispose();
            showMainMenu();
        });

        bottomPanel.add(backBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(gamesPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        gameFrame.add(mainPanel);
        gameFrame.setVisible(true);
    }

    private static JPanel createGameCard(String icon, String title, String description, 
                                       Color color, java.awt.event.ActionListener action) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout());
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_COLOR);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(null);
            }
        });

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel iconLabel = new JLabel(icon, JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>", JLabel.CENTER);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(new Color(108, 117, 125));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(iconLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(descLabel);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        card.setBorder(BorderFactory.createCompoundBorder(
            card.getBorder(),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        return card;
    }

    private static JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }

    private static void showStyledMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(null, message, title, messageType);
    }

    // Enhanced Profile class
    public static class EnhancedProfile {
        private String username;
        private Timer refreshTimer;
        private JFrame frame;
        private Map<String, JLabel> scoreLabels;
        private Map<String, JLabel> trendLabels;
        private DecimalFormat df = new DecimalFormat("#.##");

        public EnhancedProfile(String username) {
            this.username = username;
            this.scoreLabels = new HashMap<>();
            this.trendLabels = new HashMap<>();
            showProfile();
        }

        private void showProfile() {
            frame = new JFrame("Player Profile - " + username);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(1000, 750);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);

            JPanel mainPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(67, 56, 202),
                        0, getHeight(), new Color(147, 51, 234)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            mainPanel.setLayout(new BorderLayout());

            JPanel headerPanel = createProfileHeaderPanel();
            mainPanel.add(headerPanel, BorderLayout.NORTH);

            JPanel contentPanel = createProfileContentPanel();
            mainPanel.add(contentPanel, BorderLayout.CENTER);

            JPanel bottomPanel = createProfileBottomPanel();
            mainPanel.add(bottomPanel, BorderLayout.SOUTH);

            refreshTimer = new Timer(2000, e -> updateScores());
            refreshTimer.start();

            frame.add(mainPanel);
            frame.setVisible(true);
            
            updateScores();
        }

        private JPanel createProfileHeaderPanel() {
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setOpaque(false);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

            JPanel userPanel = new JPanel();
            userPanel.setOpaque(false);
            userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));

            JLabel avatarLabel = new JLabel("👤", JLabel.CENTER);
            avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
            avatarLabel.setForeground(Color.WHITE);
            avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel nameLabel = new JLabel(username, JLabel.CENTER);
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
            nameLabel.setForeground(Color.WHITE);
            nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel statusLabel = new JLabel("🏆 Reaction Master", JLabel.CENTER);
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            statusLabel.setForeground(new Color(255, 255, 255, 180));
            statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            userPanel.add(avatarLabel);
            userPanel.add(Box.createVerticalStrut(10));
            userPanel.add(nameLabel);
            userPanel.add(Box.createVerticalStrut(8));
            userPanel.add(statusLabel);

            headerPanel.add(userPanel, BorderLayout.CENTER);

            return headerPanel;
        }

        private JPanel createProfileContentPanel() {
            JPanel contentPanel = new JPanel(new BorderLayout());
            contentPanel.setOpaque(false);
            contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));

            // Stats cards on left
            JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
            statsPanel.setOpaque(false);
            statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));

            statsPanel.add(createScoreCard("Reaction", Database.ReactionTimeGame, "⚡", 
                new Color(231, 76, 60), " ms"));
            statsPanel.add(createScoreCard("Sequence", Database.SequenceMemory, "🧠", 
                new Color(155, 89, 182), " lvl"));
            statsPanel.add(createScoreCard("Aim", Database.AimTrainer, "🎯", 
                new Color(52, 152, 219), " ms"));
            statsPanel.add(createScoreCard("Visual", Database.VisualMemory, "👁️", 
                new Color(46, 204, 113), " lvl"));

            // History panel on right
            JPanel historyPanel = createHistoryPanel();

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, 
                statsPanel, historyPanel);
            splitPane.setOpaque(false);
            splitPane.setDividerLocation(480);
            splitPane.setEnabled(false);

            contentPanel.add(splitPane, BorderLayout.CENTER);

            return contentPanel;
        }

        private JPanel createScoreCard(String gameName, int gameId, String icon, 
                                      Color color, String unit) {
            JPanel card = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    GradientPaint gradient = new GradientPaint(
                        0, 0, Color.WHITE,
                        0, getHeight(), new Color(248, 250, 252)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                }
            };
            card.setLayout(new BorderLayout());
            card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            card.setOpaque(false);

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            headerPanel.setOpaque(false);

            JLabel iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

            JLabel nameLabel = new JLabel(gameName);
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            nameLabel.setForeground(new Color(51, 65, 85));

            headerPanel.add(iconLabel);
            headerPanel.add(Box.createHorizontalStrut(10));
            headerPanel.add(nameLabel);

            JPanel scorePanel = new JPanel();
            scorePanel.setOpaque(false);
            scorePanel.setLayout(new BoxLayout(scorePanel, BoxLayout.Y_AXIS));

            JLabel scoreLabel = new JLabel("Loading...", JLabel.CENTER);
            scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
            scoreLabel.setForeground(color);
            scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel trendLabel = new JLabel("", JLabel.CENTER);
            trendLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            trendLabel.setForeground(new Color(100, 116, 139));
            trendLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            scoreLabels.put(String.valueOf(gameId), scoreLabel);
            trendLabels.put(String.valueOf(gameId), trendLabel);

            scorePanel.add(Box.createVerticalStrut(15));
            scorePanel.add(scoreLabel);
            scorePanel.add(Box.createVerticalStrut(8));
            scorePanel.add(trendLabel);

            card.add(headerPanel, BorderLayout.NORTH);
            card.add(scorePanel, BorderLayout.CENTER);

            return card;
        }

        private JPanel createHistoryPanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setOpaque(false);

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setOpaque(false);

            JLabel titleLabel = new JLabel("📜 Recent Games");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(Color.WHITE);

            headerPanel.add(titleLabel);

            // Game selector
            String[] games = {"Reaction Time", "Sequence Memory", "Aim Trainer", "Visual Memory"};
            JComboBox<String> gameSelector = new JComboBox<>(games);
            gameSelector.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            // Table for history
            String[] columns = {"Score", "Date/Time"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            JTable historyTable = new JTable(model);
            historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            historyTable.setRowHeight(25);
            historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
            
            JScrollPane scrollPane = new JScrollPane(historyTable);
            scrollPane.setPreferredSize(new Dimension(300, 400));

            gameSelector.addActionListener(e -> {
                int selectedIndex = gameSelector.getSelectedIndex();
                int gameId = selectedIndex + 1;
                updateHistoryTable(model, gameId);
            });

            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setOpaque(false);
            topPanel.add(headerPanel, BorderLayout.WEST);
            topPanel.add(gameSelector, BorderLayout.EAST);

            panel.add(topPanel, BorderLayout.NORTH);
            panel.add(scrollPane, BorderLayout.CENTER);

            // Load initial history
            updateHistoryTable(model, 1);

            return panel;
        }

        private void updateHistoryTable(DefaultTableModel model, int gameId) {
            model.setRowCount(0);
            
            List<Database.GameSession> sessions = 
                Database.getGameSessions(username, gameId);
            
            String unit = (gameId == 1 || gameId == 3) ? " ms" : " lvl";
            
            for (Database.GameSession session : sessions) {
                model.addRow(new Object[]{
                    session.score + unit,
                    session.getFormattedTime()
                });
            }
            
            if (sessions.isEmpty()) {
                model.addRow(new Object[]{"No games played yet", ""});
            }
        }

        private JPanel createProfileBottomPanel() {
            JPanel bottomPanel = new JPanel();
            bottomPanel.setOpaque(false);
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 40, 25, 40));
            bottomPanel.setLayout(new FlowLayout());

            JButton refreshBtn = createProfileButton("🔄 Refresh", new Color(34, 197, 94));
            refreshBtn.addActionListener(e -> updateScores());

            JButton resetBtn = createProfileButton("🗑️ Reset All", new Color(239, 68, 68));
            resetBtn.addActionListener(e -> resetAllScores());

            JButton closeBtn = createProfileButton("✖️ Close", new Color(107, 114, 128));
            closeBtn.addActionListener(e -> {
                if (refreshTimer != null) refreshTimer.stop();
                frame.dispose();
            });

            bottomPanel.add(refreshBtn);
            bottomPanel.add(Box.createHorizontalStrut(10));
            bottomPanel.add(resetBtn);
            bottomPanel.add(Box.createHorizontalStrut(10));
            bottomPanel.add(closeBtn);

            return bottomPanel;
        }

        private JButton createProfileButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setForeground(Color.WHITE);
            button.setBackground(color);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(color.brighter());
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(color);
                }
            });

            return button;
        }

        private void updateScores() {
            SwingUtilities.invokeLater(() -> {
                Database.UserGameStats stats = Database.getAllStats(username);
                
                updateScoreDisplay("1", stats.reactionTimeMs, " ms");
                updateScoreDisplay("2", stats.sequenceLevel, " lvl");
                updateScoreDisplay("3", stats.aimTrainerMs, " ms");
                updateScoreDisplay("4", stats.visualLevel, " lvl");
            });
        }

        private void updateScoreDisplay(String gameId, int value, String unit) {
            JLabel label = scoreLabels.get(gameId);
            JLabel trendLabel = trendLabels.get(gameId);
            
            if (label != null) {
                if (value == 0) {
                    label.setText("Not played");
                    if (trendLabel != null) {
                        trendLabel.setText("Play to set your first score!");
                    }
                } else {
                    label.setText(value + unit);
                    if (trendLabel != null) {
                        trendLabel.setText("Personal best score");
                        trendLabel.setForeground(new Color(100, 116, 139));
                    }
                }
            }
        }

        private void resetAllScores() {
            int result = JOptionPane.showConfirmDialog(
                frame,
                "⚠️ Are you sure you want to reset all scores?\nThis will delete all game history and cannot be undone!",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (result == JOptionPane.YES_OPTION) {
                if (Database.resetAllScores(username)) {
                    JOptionPane.showMessageDialog(frame, "✅ All scores have been reset!", 
                        "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
                    updateScores();
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Error resetting scores",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}