package fr.centralesupelec.biblio;

import fr.centralesupelec.biblio.dataclasses.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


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

    // The mapper interface.
    // Needed because ResultSet.get* can throw an SQLException (so, "default" lambdas cannot be used)
    @FunctionalInterface
    private interface RowMapper<T> {
        T apply(ResultSet rs) throws SQLException;
    }


    private static final Map<Class<?>, RowMapper<?>> mappers = new HashMap<>();


    static {
        /*
         * Mappers definition.
         * Maybe one could write less code by using reflection to "guess" classes constructor signature
         */

        /* "Simple" tables, without foreign keys */
        mappers.put(Writer.class, (RowMapper<Writer>) rs -> new Writer(
                rs.getInt(1),
                rs.getString(2),
                rs.getString(3),
                rs.getDate(4)
        ));

        mappers.put(Contributor.class, (RowMapper<Contributor>) rs -> new Contributor(
                rs.getInt(1),
                rs.getString(2),
                rs.getString(3)
        ));

        mappers.put(BorrowGroup.class, (RowMapper<BorrowGroup>) rs -> new BorrowGroup(
                rs.getInt(1),
                rs.getString(2),
                rs.getInt(3),
                rs.getInt(4)
        ));

        /* Tables with foreign keys, careful on the order (we never know) */
        mappers.put(User.class, (RowMapper<User>) rs -> new User(
                rs.getInt(1),
                rs.getString(2),
                rs.getString(3),
                rs.getString(4),
                rs.getString(5),
                AdminPermissions.getFromId(rs.getInt(6)),
                instance.getById(rs.getInt(7), BorrowGroup.class)
        ));

        mappers.put(BlacklistSanction.class, (RowMapper<BlacklistSanction>) rs -> new BlacklistSanction(
                rs.getInt(1),
                rs.getDate(2),
                rs.getDate(3),
                rs.getString(4),
                instance.getById(rs.getInt(5), User.class)
        ));

        mappers.put(Book.class, (RowMapper<Book>) rs -> new Book(
                rs.getInt(1),
                rs.getString(2),
                rs.getInt(3),
                new ArrayList<>(), // TODO Many-to-Many keywords
                new ArrayList<>()  // TODO Many-to-Many Writers
        ));

        mappers.put(Edition.class, (RowMapper<Edition>) rs -> new Edition(
                rs.getString(1),  // Only String id: ISBN
                rs.getString(2),
                rs.getInt(3),
                instance.getById(rs.getInt(4), Book.class),
                new ArrayList<>() // TODO Many-to-Many Contributors
        ));

        mappers.put(PhysicalBook.class, (RowMapper<PhysicalBook>) rs -> new PhysicalBook(
                rs.getInt(1),
                rs.getString(2),
                rs.getString(3),
                instance.getById(rs.getString(4))
        ));

        mappers.put(BorrowEntry.class,  (RowMapper<BorrowEntry>) rs -> new BorrowEntry(
                rs.getInt(1),
                rs.getDate(2),
                rs.getDate(3),
                rs.getBoolean(4),
                instance.getById(rs.getInt(5), PhysicalBook.class),
                instance.getById(rs.getInt(6), User.class)
        ));

        mappers.put(BorrowRequest.class, (RowMapper<BorrowRequest>) rs -> new BorrowRequest(
                rs.getInt(1),
                rs.getDate(2),
                rs.getString(3),
                instance.getById(rs.getString(4)),
                instance.getById(rs.getInt(5), User.class)
        ));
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

    private <T> T withRow(DatabaseTables table, int id, RowMapper<T> lambda) throws SQLException {
        try(
                PreparedStatement statement = prepareStatement(
                        "SELECT * FROM " + table.getSqlName() + " WHERE id = ?"
                )
        ) {
            statement.setInt(1, id);
            ResultSet rs =  statement.executeQuery();

            if(rs.next())
                return lambda.apply(rs);
            else
                return null;
        }
    }

    // Overcharge for Edition (the id being a String, not an int).
    private Edition withRow(String isbn, RowMapper<Edition> lambda) throws SQLException {
        try(
                PreparedStatement statement = prepareStatement(
                        "SELECT * FROM " + DatabaseTables.EDITIONS.getSqlName() + " WHERE isbn = ?"
                )
        ) {
            statement.setString(1, isbn);
            ResultSet rs =  statement.executeQuery();

            if(rs.next())
                return lambda.apply(rs);
            else
                return null; // Value returned when id not found, maybe throwing an error might be better
        }
    }

    /**
     * This method allows to get any object stored in database from its id.
     * This is where the whole mapper things get used.
     * We maybe could have used a class switch case block, but this is more time efficient
     * thanks to the HashMap O(1) access (it is also cooler tbh).
     */
    public <T> T getById(int id, Class<T> clazz) throws SQLException {
        DatabaseTables table = DatabaseTables.fromLinkedClass(clazz);
        return clazz.cast(withRow(table, id, mappers.get(clazz)));
    }

    @SuppressWarnings("unchecked")  // unchecked casting ; we implicitly assume the Edition type
    public Edition getById(String isbn) throws SQLException {
        // DatabaseTables is Edition, it is the only one with a string id.
        return withRow(isbn, (RowMapper<Edition>) mappers.get(Edition.class));
    }
}
