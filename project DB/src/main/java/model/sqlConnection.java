package model;

import java.sql.*;
import io.github.cdimascio.dotenv.Dotenv;

public class sqlConnection {

    private static final Dotenv dotenv = Dotenv.load();
    private static final String url = getEnvOrDefault("DB_URL", "jdbc:mysql://localhost:3306/my_question");
    private static final String userName = getEnvOrDefault("DB_USER", "root");
    private static final String password = getEnvOrDefault("DB_PASSWORD", "");
    public Connection con;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    public sqlConnection() {
        this.con = getConnection();
    }

    private static String getEnvOrDefault(String envVar, String defaultValue) {
        String value = dotenv.get(envVar);
        return value != null ? value : defaultValue;
    }

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(url, userName, password);
            return conn;
        } catch (SQLException e) {
            System.err.println("Error getting connection in sqlConnection: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void executeQuery(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        try (Statement st = con.createStatement()) {
            st.execute(query);
        } catch (SQLException ex) {
            System.err.println("Error executing query: " + ex.getMessage());
            throw ex;
        }
    }

    public void executeUpdate(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        try (Statement st = con.createStatement()) {
            st.executeUpdate(query);
        } catch (SQLException ex) {
            System.err.println("Error executing update: " + ex.getMessage());
            throw ex;
        }
    }

    public String executeQueryAndGetResult(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        try (Statement st = con.createStatement()) {
            try (ResultSet rs = st.executeQuery(query)) {
                StringBuilder result = new StringBuilder();
                while (rs.next()) {
                    result.append(rs.getString(1)).append("\n");
                }
                return result.toString();
            }
        } catch (SQLException ex) {
            System.err.println("Error executing query and retrieving results: " + ex.getMessage());
            throw ex;
        }
    }

    public void saveQuestionToDB(Question question) throws SQLException {
        if (question == null) {
            return;
        }
        try {
            if (question instanceof AmericanQuestion) {
                AmericanQuestion temp = (AmericanQuestion) question;
                String sql = "INSERT INTO multiple_choice (questionID, answer) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, temp.getQuestionID());
                    ps.setString(2, temp.getAnsList().toString());
                    ps.executeUpdate();
                }
            } else {
                String sql = "INSERT INTO open_question (questionID, answer) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, question.getQuestionID());
                    ps.setString(2, question.getAnswer().getAnswer());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving question to DB: " + e.getMessage());
            throw e;
        }
    }

    public void closeMySql() {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
