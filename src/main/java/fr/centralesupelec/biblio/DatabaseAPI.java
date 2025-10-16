package fr.centralesupelec.biblio;

import java.sql.*;

public class DatabaseAPI {
    /* Constants */
    private static final String url = "jdbc:mysql://localhost:3306/library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String user = "library";
    private static final String password = "StrongPassword";

    /*
     * Singleton structure
     */
    private static final DatabaseAPI instance = new DatabaseAPI();
    public static DatabaseAPI getInstance() {
        return instance;
    }

    /* Fields */
    private final Connection connection;


    /* Constructor */
    private DatabaseAPI() {
        try {
            this.connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e){
            throw new RuntimeException("Connection to the database could not be established.", e);
        }
    }

    public void close() {
        try {
            this.connection.close();
        } catch (SQLException ignored) {}
    }
    
    /* 
    Methods to prepare statements
    Those exceptions are not really useful (connection errors, not results / SQL mistakes)
        so we filter them away.
    */
    public Statement createStatement() {  // public for testing; will be set private
        try {
            return this.connection.createStatement();
        } catch (SQLException e) {
            throw new RuntimeException("Could not create statement.", e);
        }
    }

    private PreparedStatement prepareStatement(String query) {
        try {
            return this.connection.prepareStatement(query);
        } catch (SQLException e) {
            throw new RuntimeException("Could not create prepared statement.", e);
        }
    }
}
