package com.voting.database;

import com.voting.model.User;
import com.voting.model.Candidate;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:h2:./data/voting;AUTO_SERVER=TRUE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            createTables(conn);
            insertDefaultData(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(100) NOT NULL,
                role VARCHAR(20) NOT NULL,
                full_name VARCHAR(100) NOT NULL,
                has_voted BOOLEAN DEFAULT FALSE
            )""";

        String createCandidatesTable = """
            CREATE TABLE IF NOT EXISTS candidates (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                party VARCHAR(100) NOT NULL,
                description TEXT,
                vote_count INT DEFAULT 0
            )""";

        conn.createStatement().execute(createUsersTable);
        conn.createStatement().execute(createCandidatesTable);
    }

    private static void insertDefaultData(Connection conn) throws SQLException {
        // Insert admin user if not exists
        String checkAdmin = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        ResultSet rs = conn.createStatement().executeQuery(checkAdmin);
        rs.next();
        if (rs.getInt(1) == 0) {
            String insertAdmin = "INSERT INTO users (username, password, role, full_name) VALUES ('admin', 'admin123', 'ADMIN', 'System Administrator')";
            conn.createStatement().execute(insertAdmin);
        }

        // Insert sample candidates if not exists
        String checkCandidates = "SELECT COUNT(*) FROM candidates";
        rs = conn.createStatement().executeQuery(checkCandidates);
        rs.next();
        if (rs.getInt(1) == 0) {
            String[] candidates = {
                "INSERT INTO candidates (name, party, description) VALUES ('John Smith', 'Democratic Party', 'Experienced leader focused on education and healthcare')",
                "INSERT INTO candidates (name, party, description) VALUES ('Sarah Johnson', 'Republican Party', 'Business-oriented candidate promoting economic growth')",
                "INSERT INTO candidates (name, party, description) VALUES ('Mike Davis', 'Independent', 'Environmental advocate and community organizer')"
            };
            for (String sql : candidates) {
                conn.createStatement().execute(sql);
            }
        }
    }

    public static User authenticateUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));
                user.setFullName(rs.getString("full_name"));
                user.setHasVoted(rs.getBoolean("has_voted"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<Candidate> getAllCandidates() {
        List<Candidate> candidates = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT * FROM candidates ORDER BY name";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            while (rs.next()) {
                Candidate candidate = new Candidate();
                candidate.setId(rs.getInt("id"));
                candidate.setName(rs.getString("name"));
                candidate.setParty(rs.getString("party"));
                candidate.setDescription(rs.getString("description"));
                candidate.setVoteCount(rs.getInt("vote_count"));
                candidates.add(candidate);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return candidates;
    }

    public static List<User> getAllVoters() {
        List<User> voters = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT * FROM users WHERE role = 'VOTER' ORDER BY full_name";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                user.setHasVoted(rs.getBoolean("has_voted"));
                voters.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return voters;
    }

    public static boolean addCandidate(Candidate candidate) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "INSERT INTO candidates (name, party, description) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, candidate.getName());
            stmt.setString(2, candidate.getParty());
            stmt.setString(3, candidate.getDescription());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean addVoter(User voter) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "INSERT INTO users (username, password, role, full_name) VALUES (?, ?, 'VOTER', ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, voter.getUsername());
            stmt.setString(2, voter.getPassword());
            stmt.setString(3, voter.getFullName());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean castVote(int userId, int candidateId) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            conn.setAutoCommit(false);
            
            // Update candidate vote count
            String updateCandidate = "UPDATE candidates SET vote_count = vote_count + 1 WHERE id = ?";
            PreparedStatement stmt1 = conn.prepareStatement(updateCandidate);
            stmt1.setInt(1, candidateId);
            
            // Mark user as voted
            String updateUser = "UPDATE users SET has_voted = TRUE WHERE id = ?";
            PreparedStatement stmt2 = conn.prepareStatement(updateUser);
            stmt2.setInt(1, userId);
            
            boolean success = stmt1.executeUpdate() > 0 && stmt2.executeUpdate() > 0;
            if (success) {
                conn.commit();
            } else {
                conn.rollback();
            }
            return success;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean deleteCandidate(int candidateId) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "DELETE FROM candidates WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, candidateId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}