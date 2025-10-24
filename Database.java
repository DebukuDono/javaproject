package db;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Database{
    private static final String URL = "jdbc:mariadb://localhost:3306/reflux";
    private static final String USER = "root";
    private static final String PASSWORD = "69420";
    
    // Game ID constants
    public static final int REACTION_TIME_GAME = 1;
    public static final int SEQUENCE_MEMORY_GAME = 2;
    public static final int AIM_TRAINER_GAME = 3;
    public static final int VISUAL_MEMORY_GAME = 4;
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    /**
     * Record a game session and update high score if necessary
     */
    public static boolean recordGameSession(String username, int gameId, int score, long durationMs) {
        try (Connection conn = getConnection()) {
            // Get user ID
            int userId = getUserId(conn, username);
            if (userId == -1) return false;
            
            // Insert game session
            String sessionSql = "INSERT INTO game_sessions (user_id, game_id, score, duration_ms, played_at) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sessionSql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, gameId);
                stmt.setInt(3, score);
                stmt.setLong(4, durationMs);
                stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                stmt.executeUpdate();
            }
            
            // Update user_stats with high score
            updateHighScore(conn, userId, gameId, score);
            
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get user ID from username
     */
    private static int getUserId(Connection conn, String username) throws SQLException {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        return -1;
    }
    
    /**
     * Update high score in user_stats
     */
    private static void updateHighScore(Connection conn, int userId, int gameId, int score) throws SQLException {
        // Check if record exists
        String checkSql = "SELECT high_score FROM user_stats WHERE user_id = ? AND game_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, gameId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int currentHigh = rs.getInt("high_score");
                // Update only if new score is better
                // For reaction/aim games, LOWER is better; for memory games, HIGHER is better
                boolean isLowerBetter = (gameId == REACTION_TIME_GAME || gameId == AIM_TRAINER_GAME);
                boolean shouldUpdate = isLowerBetter ? 
                    (score < currentHigh || currentHigh == 0) : 
                    (score > currentHigh);
                
                if (shouldUpdate) {
                    String updateSql = "UPDATE user_stats SET high_score = ?, last_played = ? WHERE user_id = ? AND game_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, score);
                        updateStmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                        updateStmt.setInt(3, userId);
                        updateStmt.setInt(4, gameId);
                        updateStmt.executeUpdate();
                    }
                }
            } else {
                // Insert new record
                String insertSql = "INSERT INTO user_stats (user_id, game_id, high_score, last_played) VALUES (?, ?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, userId);
                    insertStmt.setInt(2, gameId);
                    insertStmt.setInt(3, score);
                    insertStmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                    insertStmt.executeUpdate();
                }
            }
        }
    }
    
    /**
     * Get all stats for a user
     */
    public static UserGameStats getAllStats(String username) {
        UserGameStats stats = new UserGameStats();
        
        try (Connection conn = getConnection()) {
            int userId = getUserId(conn, username);
            if (userId == -1) return stats;
            
            String sql = "SELECT game_id, high_score FROM user_stats WHERE user_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    int gameId = rs.getInt("game_id");
                    int score = rs.getInt("high_score");
                    
                    switch (gameId) {
                        case REACTION_TIME_GAME:
                            stats.reactionTimeMs = score;
                            break;
                        case SEQUENCE_MEMORY_GAME:
                            stats.sequenceLevel = score;
                            break;
                        case AIM_TRAINER_GAME:
                            stats.aimTrainerMs = score;
                            break;
                        case VISUAL_MEMORY_GAME:
                            stats.visualLevel = score;
                            break;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stats;
    }
    
    /**
     * Get game sessions for a specific game
     */
    public static List<GameSession> getGameSessions(String username, int gameId) {
        List<GameSession> sessions = new ArrayList<>();
        
        try (Connection conn = getConnection()) {
            int userId = getUserId(conn, username);
            if (userId == -1) return sessions;
            
            String sql = "SELECT score, duration_ms, played_at FROM game_sessions " +
                        "WHERE user_id = ? AND game_id = ? ORDER BY played_at DESC LIMIT 20";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, gameId);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    GameSession session = new GameSession();
                    session.score = rs.getInt("score");
                    session.durationMs = rs.getLong("duration_ms");
                    session.playedAt = rs.getTimestamp("played_at").toLocalDateTime();
                    sessions.add(session);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return sessions;
    }
    

    public static boolean resetAllScores(String username) {
        try (Connection conn = getConnection()) {
            int userId = getUserId(conn, username);
            if (userId == -1) return false;
            
            String deleteSessionsSql = "DELETE FROM game_sessions WHERE user_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteSessionsSql)) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }
            
            String deleteStatsSql = "DELETE FROM user_stats WHERE user_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteStatsSql)) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }
            
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static class UserGameStats {
        public int reactionTimeMs = 0;
        public int sequenceLevel = 0;
        public int aimTrainerMs = 0;
        public int visualLevel = 0;
    }
    
    public static class GameSession {
        public int score;
        public long durationMs;
        public LocalDateTime playedAt;
        
        private static final DateTimeFormatter formatter = 
            DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        
        public String getFormattedTime() {
            return playedAt.format(formatter);
        }
    }
    
    // Additional helper methods for Database.java compatibility
    public static final int ReactionTimeGame = REACTION_TIME_GAME;
    public static final int SequenceMemory = SEQUENCE_MEMORY_GAME;
    public static final int AimTrainer = AIM_TRAINER_GAME;
    public static final int VisualMemory = VISUAL_MEMORY_GAME;
}