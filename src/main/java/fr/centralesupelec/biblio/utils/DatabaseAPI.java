package fr.centralesupelec.biblio.utils;

import fr.centralesupelec.biblio.sql_dataclasses.*;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.PrimaryKeyIdentifiedTable;
import fr.centralesupelec.biblio.sql_tables.SqlTable;
import fr.centralesupelec.biblio.sql_tables.UserForeignKeyContract;

import java.sql.*;
import java.sql.Date;
import java.util.*;
import java.util.function.Function;

/*
 * This class centralizes every database interactions. It serves multiple purposes:
 *  - Not be bothered with any SQL things everywhere else in the code
 *  - Prevent code repetition
 *  - Allows the implementation of a remote server and/or an online API:
 *      by centralizing SQL here, we make sure the other parts of the code only relies on methods / specific objects.
 *
 * For now, it uses a singleton structure. If it were to be changed, be careful with instances management.
 * This class is not thread-safe: depending on what you do, the implementation of Lock might be necessary.
 */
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

    // Needed because PreparedStatement.set* can throw a SQLException (so, "default" lambdas cannot be used)
    @FunctionalInterface
    private interface PreparedStatementSetter<T> {
        void set(int pos, T value) throws SQLException;
    }

    // Abstraction needed so fetchEntries can set different types (see method definition).
    private record SetVariable<T>(T value, Function<PreparedStatement, PreparedStatementSetter<T>> setterFetcher) {

        public void set(PreparedStatement st, int pos) throws SQLException {
            setterFetcher.apply(st).set(pos, value);
        }

        public static SetVariable<String> get(String s) {
            return new SetVariable<>(s, st -> ((int pos, String s2) -> st.setString(pos, s2)));
        }

        public static SetVariable<Integer> get(Integer i) {
            return new SetVariable<>(i, st -> ((int pos, Integer i2) -> st.setInt(pos, i2)));
        }

        public static SetVariable<Date> get(Date d) {
            return new SetVariable<>(d, st -> ((int pos, Date d2) -> st.setDate(pos, d2)));
        }

        // Unsupported for Java 17 :(
        /*public static <T> SetVariable get(T o) {
            return switch(o) {
                case String s -> SetVariable.get(s);
                case Integer i -> SetVariable.get(i);
                case Date d -> SetVariable.get((Date) d);
            };
        }*/

        // Method to use in case of unknown type
        public static <T> SetVariable<?> getUnknown(T o) {
            if(o instanceof String) return SetVariable.get((String) o);
            if(o instanceof Integer) return SetVariable.get((Integer) o);
            if(o instanceof Date) return SetVariable.get((Date) o);
            return null; // Not supported
        }
    }

    // The mapper interface.
    // Needed because ResultSet.get* can throw a SQLException (so, "default" lambdas cannot be used)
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
        // Keywords (careful with that assertion).
        mappers.put(String.class, (RowMapper<String>) rs -> rs.getString(DatabaseTables.KEYWORDS.WORD));

        mappers.put(Writer.class, (RowMapper<Writer>) rs -> new Writer(
                rs.getInt(DatabaseTables.WRITERS.ID),
                rs.getString(DatabaseTables.WRITERS.FIRST_NAME),
                rs.getString(DatabaseTables.WRITERS.LAST_NAME),
                rs.getDate(DatabaseTables.WRITERS.BIRTHDATE)
        ));

        mappers.put(Contributor.class, (RowMapper<Contributor>) rs -> new Contributor(
                rs.getInt(DatabaseTables.CONTRIBUTORS.ID),
                rs.getString(DatabaseTables.CONTRIBUTORS.FIRST_NAME),
                rs.getString(DatabaseTables.CONTRIBUTORS.LAST_NAME)
        ));

        mappers.put(BorrowGroup.class, (RowMapper<BorrowGroup>) rs -> new BorrowGroup(
                rs.getInt(DatabaseTables.BORROW_GROUP.ID),
                rs.getString(DatabaseTables.BORROW_GROUP.NAME),
                rs.getInt(DatabaseTables.BORROW_GROUP.MAX_AMOUNT),
                rs.getInt(DatabaseTables.BORROW_GROUP.MAX_DURATION)
        ));

        /* Tables with foreign keys, careful on the order (we never know) */
        mappers.put(User.class, (RowMapper<User>) rs -> new User(
                rs.getInt(DatabaseTables.USERS.ID),
                rs.getString(DatabaseTables.USERS.EMAIL),
                rs.getString(DatabaseTables.USERS.FIRST_NAME),
                rs.getString(DatabaseTables.USERS.LAST_NAME),
                rs.getString(DatabaseTables.USERS.PASSWORD),
                AdminPermissions.getFromId(rs.getInt(DatabaseTables.USERS.PERMISSION)),
                instance.getById(rs.getInt(DatabaseTables.USERS.BORROW_GROUP), BorrowGroup.class)
        ));

        mappers.put(BlacklistSanction.class, (RowMapper<BlacklistSanction>) rs -> new BlacklistSanction(
                rs.getInt(DatabaseTables.BLACKLIST_SANCTION.ID),
                rs.getDate(DatabaseTables.BLACKLIST_SANCTION.START),
                rs.getDate(DatabaseTables.BLACKLIST_SANCTION.END),
                rs.getString(DatabaseTables.BLACKLIST_SANCTION.DESCRIPTION),
                instance.getById(rs.getInt(DatabaseTables.BLACKLIST_SANCTION.USER), User.class)
        ));

        mappers.put(Book.class, (RowMapper<Book>) rs -> new Book(
                rs.getInt(DatabaseTables.BOOKS.ID),
                rs.getString(DatabaseTables.BOOKS.TITLE),
                rs.getInt(DatabaseTables.BOOKS.FIRST_RELEASE_YEAR),
                instance.getWritersOfBook(rs.getInt(DatabaseTables.BOOKS.ID)),
                instance.getKeywordsOfBook(rs.getInt(DatabaseTables.BOOKS.ID))
        ));

        mappers.put(Edition.class, (RowMapper<Edition>) rs -> new Edition(
                rs.getString(DatabaseTables.EDITIONS.ISBN),  // Only String id: ISBN
                rs.getString(DatabaseTables.EDITIONS.EDITOR),
                rs.getInt(DatabaseTables.EDITIONS.RELEASE_YEAR),
                instance.getById(rs.getInt(DatabaseTables.EDITIONS.BOOK), Book.class),
                instance.getContributorsOfEdition(rs.getString(DatabaseTables.EDITIONS.ISBN))
        ));

        mappers.put(PhysicalBook.class, (RowMapper<PhysicalBook>) rs -> new PhysicalBook(
                rs.getInt(DatabaseTables.STOCK.ID),
                rs.getString(DatabaseTables.STOCK.CONDITION),
                rs.getString(DatabaseTables.STOCK.ADDITIONAL_INFO),
                instance.getById(rs.getString(DatabaseTables.STOCK.ISBN))
        ));

        mappers.put(BorrowEntry.class,  (RowMapper<BorrowEntry>) rs -> new BorrowEntry(
                rs.getInt(DatabaseTables.BORROW_HISTORY.ID),
                rs.getDate(DatabaseTables.BORROW_HISTORY.START),
                rs.getDate(DatabaseTables.BORROW_HISTORY.DUE_TO),
                rs.getBoolean(DatabaseTables.BORROW_HISTORY.RETRIEVED),
                instance.getById(rs.getInt(DatabaseTables.BORROW_HISTORY.STOCK_ID), PhysicalBook.class),
                instance.getById(rs.getInt(DatabaseTables.BORROW_HISTORY.USER), User.class)
        ));

        mappers.put(BorrowRequest.class, (RowMapper<BorrowRequest>) rs -> new BorrowRequest(
                rs.getInt(DatabaseTables.BORROW_REQUEST.ID),
                rs.getDate(DatabaseTables.BORROW_REQUEST.SENT_DATE),
                rs.getString(DatabaseTables.BORROW_REQUEST.STATUS),
                instance.getById(rs.getString(DatabaseTables.BORROW_REQUEST.ISBN)),
                instance.getById(rs.getInt(DatabaseTables.BORROW_REQUEST.USER), User.class)
        ));
    }


    /* Fields */
    private final Connection connection;


    /* Constructor */
    private DatabaseAPI() {
        try {
            this.connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e){
            // TODO better exception management to be done there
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

    private <T> T withRow(SqlTable table, int id, RowMapper<T> lambda) throws SQLException {
        try(
                PreparedStatement statement = prepareStatement(
                        "SELECT * FROM " + table.getTableName() + " WHERE id = ?"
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
                        "SELECT * FROM " + DatabaseTables.EDITIONS.getTableName() + " WHERE isbn = ?"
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
     * A more general definition of "withRow" : allows to search the database and fetch multiple entries.
     * Values to set are specified through the SetVariable class, so that it is possible to use PreparedStatement::set*
     * method adapted to variable type.
     */
    private <T> List<T> fetchEntries(Class<T> resultClass, String requestToPrepare,
                                     SetVariable<?>[] variableToSet) throws SQLException {
        try(
                PreparedStatement stmt = prepareStatement(
                        requestToPrepare
                )
        ){

            for (int i = 0; i < variableToSet.length; i++) {
                variableToSet[i].set(stmt, i + 1);
            }

            ResultSet rs =  stmt.executeQuery();
            List<T> results = new ArrayList<>();

            while(rs.next())
                results.add(resultClass.cast(mappers.get(resultClass).apply(rs)));

            return results;
        }
    }

    /**
     * This method allows to get any object stored in database from its id.
     * This is where the whole mapper things get used.
     * We maybe could have used a class switch case block, but this is more time efficient
     * thanks to the HashMap O(1) access (it is also cooler tbh).
     */
    public <T> T getById(int id, Class<T> clazz) throws SQLException {
        SqlTable table = DatabaseTables.fromLinkedClass(clazz);
        return clazz.cast(withRow(table, id, mappers.get(clazz)));
    }

    @SuppressWarnings("unchecked")  // unchecked casting ; we implicitly assume the Edition type
    public Edition getById(String isbn) throws SQLException {
        // SqlTable is Edition, it is the only one with a string id.
        return withRow(isbn, (RowMapper<Edition>) mappers.get(Edition.class));
    }

    public <T> List<T> getRows(Class<T> clazz){
        try {
            SqlTable table = DatabaseTables.fromLinkedClass(clazz);
            return fetchEntries(
                    clazz, String.format("SELECT * FROM %s", table.getTableName()), new SetVariable[0]
            );
        } catch (SQLException e) {
            Logs.error(e);
            return null;
        }
    }

    public List<BorrowRequest> getPendingBorrowRequests(){
        try {
            return fetchEntries(
                    BorrowRequest.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s = ?",
                            DatabaseTables.BORROW_REQUEST.getTableName(), DatabaseTables.BORROW_REQUEST.STATUS
                    ),
                    new SetVariable[]{SetVariable.get(BorrowRequest.StatusValues.PENDING.toString())}
            );
        } catch (SQLException e){
            Logs.error(e);
            return null;
        }
    }

    public List<BorrowEntry> getCurrentlyBorrowedBy(int userId){
        try {
            return fetchEntries(
                    BorrowEntry.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s = ? AND %s = FALSE AND %s < NOW()",
                            DatabaseTables.BORROW_HISTORY.getTableName(), DatabaseTables.BORROW_HISTORY.USER,
                            DatabaseTables.BORROW_HISTORY.RETRIEVED, DatabaseTables.BORROW_HISTORY.START
                    ),
                    new SetVariable[]{SetVariable.get(userId)}
            );
        } catch (SQLException e){
            Logs.error(e);
            return null;
        }
    }
    
    public List<Contributor> getContributorsOfEdition(String isbn) {
        try {
            return fetchEntries(
                    Contributor.class,
                    String.format(
                            "SELECT %s, %s, %s FROM %s INNER JOIN %s ON %s = %s WHERE %s = ?",
                            DatabaseTables.CONTRIBUTORS.ID, DatabaseTables.CONTRIBUTORS.FIRST_NAME,
                            DatabaseTables.CONTRIBUTORS.LAST_NAME, DatabaseTables.CONTRIBUTORS.getTableName(),
                            DatabaseTables.CONTRIBUTIONS.getTableName(), DatabaseTables.CONTRIBUTIONS.CONTRIBUTOR,
                            DatabaseTables.CONTRIBUTORS.ID, DatabaseTables.CONTRIBUTIONS.ISBN
                    ),
                    new SetVariable[]{SetVariable.get(isbn)}
            );

        } catch(SQLException e){
            Logs.error("Error getting contributors of edition " + isbn);
            return null;
        }
    }

    public List<String> getKeywordsOfBook(int bookId) {
        try {
            return fetchEntries(
                    String.class,
                    String.format(
                            "SELECT %s FROM %s INNER JOIN %s ON %s = %s WHERE %s = ?",
                            DatabaseTables.KEYWORDS.WORD, DatabaseTables.BOOK_KEYWORD.getTableName(),
                            DatabaseTables.KEYWORDS.getTableName(), DatabaseTables.BOOK_KEYWORD.KEYWORD,
                            DatabaseTables.KEYWORDS.ID, DatabaseTables.BOOK_KEYWORD.BOOK
                    ),
                    new SetVariable[]{ SetVariable.get(bookId) }
            );
        } catch (SQLException e){
            Logs.error("Error getting keywords of book " + bookId);
            return null;
        }
    }

    public List<Writer> getWritersOfBook(int bookId) {

        try {
            return fetchEntries(
                    Writer.class,
                    String.format(
                            "SELECT %s, %s, %s, %s FROM %s INNER JOIN %s ON %s = %s WHERE %s = ?",
                            DatabaseTables.WRITERS.ID, DatabaseTables.WRITERS.FIRST_NAME, DatabaseTables.WRITERS.LAST_NAME,
                            DatabaseTables.WRITERS.BIRTHDATE, DatabaseTables.AUTHOR_BOOK.getTableName(),
                            DatabaseTables.WRITERS.getTableName(), DatabaseTables.AUTHOR_BOOK.WRITER,
                            DatabaseTables.WRITERS.ID, DatabaseTables.AUTHOR_BOOK.BOOK
                    ),
                    new SetVariable[]{ SetVariable.get(bookId) }
            );
        } catch (SQLException e){
            Logs.error("Error getting writers of book " + bookId);
            return null;
        }
    }

    public Book getBookOfEdition(String isbn) {
        try(
                PreparedStatement stmt = prepareStatement(
                        String.format(
                                "SELECT %s, %s, %s FROM %s INNER JOIN %s ON %s = %s WHERE %s = ?",
                                DatabaseTables.BOOKS.ID, DatabaseTables.BOOKS.TITLE,
                                DatabaseTables.BOOKS.FIRST_RELEASE_YEAR, DatabaseTables.BOOKS.getTableName(),
                                DatabaseTables.EDITIONS.getTableName(), DatabaseTables.EDITIONS.BOOK,
                                DatabaseTables.BOOKS.ID, DatabaseTables.EDITIONS.ISBN
                        )
                )
        ){
            stmt.setString(1, isbn);
            ResultSet rs =  stmt.executeQuery();

            if(rs.next())
                return (Book) mappers.get(Book.class).apply(rs);

        } catch(SQLException e){
            Logs.error("Error getting book of edition " + isbn);
        }

        return null;
    }

    /* Search methods */
    private String formatForLikeRequest(String s){
        return "%" + s
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_")
                .replace("[", "![") + "%";
    }

    public <T> List<T> searchByColumn(Class<T> clazz, String column, String value) {
        try {
            SqlTable table = DatabaseTables.fromLinkedClass(clazz);

            if(!table.isValidColumn(column)){
                Logs.error(String.format("Column %s is not valid", column));
                return null;
            }

            return fetchEntries(
                    clazz,
                    String.format("SELECT * FROM %s WHERE %s LIKE ?", table.getTableName(), column),
                    new SetVariable[]{
                            SetVariable.get(formatForLikeRequest(value))
                    }
            );
        } catch (SQLException e){
            Logs.error(e);
            return null;
        }
    }

    public <T> List<T> searchByUser(Class<T> clazz, String email) {
        SqlTable table = DatabaseTables.fromLinkedClass(clazz);

        if(!(table instanceof UserForeignKeyContract))
            throw new IllegalArgumentException("Table " + table + " has no foreign key to user table.");

        try {
            return fetchEntries(
                    clazz,
                    String.format(
                            "SELECT * FROM %s JOIN %s ON %s = %s WHERE %s LIKE ?",
                            table.getTableName(), DatabaseTables.USERS.getTableName(),
                            ((UserForeignKeyContract) table).getUserForeignKeyColumn(), DatabaseTables.USERS.ID,
                            DatabaseTables.USERS.EMAIL
                    ),
                    new SetVariable[]{SetVariable.get(formatForLikeRequest(email))}
            );
        } catch (SQLException e){
            Logs.error(e);
            return null;
        }
    }

    public List<Edition> searchByTitle(String title) {
        if(title == null) return new  ArrayList<>();

        try {
            return fetchEntries(
                    Edition.class,
                    String.format(
                            "SELECT * FROM %s LEFT JOIN %s ON %s = %s WHERE %s LIKE ?",
                            DatabaseTables.EDITIONS.getTableName(), DatabaseTables.BOOKS.getTableName(),
                            DatabaseTables.EDITIONS.BOOK, DatabaseTables.BOOKS.ID ,DatabaseTables.BOOKS.TITLE
                    ),
                    new SetVariable[]{
                            SetVariable.get(formatForLikeRequest(title))
                    }
            );
        } catch (SQLException e) {
            Logs.error("Error searching by title " + title);
            return null;
        }
    }
    
    public List<Edition> searchByEdition(String isbn){
        if(isbn == null) return new  ArrayList<>();

        try {
            return fetchEntries(
                    Edition.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s LIKE ?",
                            DatabaseTables.EDITIONS.getTableName(), DatabaseTables.EDITIONS.ISBN
                    ),
                    new SetVariable[]{
                            SetVariable.get(formatForLikeRequest(isbn))
                    }
            );
        } catch (SQLException e){
            Logs.error("Error searching by edition " + isbn);
            return null;
        }
    }

    public List<Edition> searchByAuthor(String author) {
        if(author == null) return new  ArrayList<>();
        SetVariable<String>[] toSet;


        // select * from edition inner join author_book on edition.book = author_book.book inner join writer on author_book.writer = writer.id;
        String sqlReq = String.format(
                "SELECT * FROM %s INNER JOIN %s ON %s = %s INNER JOIN %s ON %s = %s",
                DatabaseTables.EDITIONS.getTableName(), DatabaseTables.AUTHOR_BOOK.getTableName(),
                DatabaseTables.EDITIONS.BOOK, DatabaseTables.AUTHOR_BOOK.BOOK, DatabaseTables.WRITERS.getTableName(),
                DatabaseTables.AUTHOR_BOOK.WRITER, DatabaseTables.WRITERS.ID
        );


        if(author.contains(" ")){

            // Yes, the following code could be made shorter using streams and/or for-loop with modulos,
            // but that would make it quite unreadable (and probably slower).

            String[] split = author.split(" ",2); // = {firstName, lastName} or vice versa

            // format them
            split[0] = formatForLikeRequest(split[0]);
            split[1] = formatForLikeRequest(split[1]);

            toSet = new SetVariable[]{
                    SetVariable.get(split[0]),
                    SetVariable.get(split[1]),
                    SetVariable.get(split[0]),
                    SetVariable.get(split[1])
            };

            sqlReq += String.format(
                    " WHERE (%s LIKE ? AND %s LIKE ?) OR (%s LIKE ? AND %s LIKE ?)",
                    DatabaseTables.WRITERS.FIRST_NAME, DatabaseTables.WRITERS.LAST_NAME,
                    DatabaseTables.WRITERS.LAST_NAME, DatabaseTables.WRITERS.FIRST_NAME
            );
        } else {
            // No splitting, we just check both entries and pray
            toSet = new SetVariable[]{
                    SetVariable.get(formatForLikeRequest(author)),
                    SetVariable.get(formatForLikeRequest(author))
            };

            sqlReq += String.format(
                    " WHERE %s LIKE ? or %s LIKE ?",
                    DatabaseTables.WRITERS.FIRST_NAME, DatabaseTables.WRITERS.LAST_NAME
            );
        }

        try {
            return fetchEntries(Edition.class, sqlReq, toSet);
        } catch (SQLException e) {
            Logs.error(e);
            return null;
        }
    }

    public List<Edition> searchByKeyword(String keywords) {
        if(keywords == null) return new ArrayList<>();
        SetVariable[] splitKeywords =
                Arrays.stream(keywords.split(" "))
                        .map(String::trim)
                        .map(this::formatForLikeRequest)
                        .map(SetVariable::get)
                        .toArray(SetVariable[]::new);

        // select * from edition inner join book_keyword on edition.book = book_keyword.book
        // inner join keyword on book_keyword.keyword = keyword.id;
        StringBuilder sqlReq = new StringBuilder(String.format(
                "SELECT * FROM %s INNER JOIN %s ON %s = %s INNER JOIN %s ON %s = %s WHERE",
                DatabaseTables.EDITIONS.getTableName(), DatabaseTables.BOOK_KEYWORD.getTableName(),
                DatabaseTables.EDITIONS.BOOK, DatabaseTables.BOOK_KEYWORD.BOOK, DatabaseTables.KEYWORDS.getTableName(),
                DatabaseTables.BOOK_KEYWORD.KEYWORD, DatabaseTables.KEYWORDS.ID
        ));

        for (int i = 0; i < splitKeywords.length; i++) {
            String link = i == 0 ? " " : " OR ";
            sqlReq.append(link).append(DatabaseTables.KEYWORDS.WORD).append(" LIKE ?");
        }

        try {
            return fetchEntries(
                    Edition.class,
                    sqlReq.toString(),
                    splitKeywords
            );
        } catch (SQLException e) {
            Logs.error(e);
            return null;
        }
    }

    /* This method is quite unoptimised, but I'm not sure I can make it any better */
    public List<PhysicalBook> getPhysicalBooksAvailableBetween(String isbn, Date start, Date end) {
        try {
            List<PhysicalBook> unavailable = fetchEntries(
                    PhysicalBook.class,
                    String.format(
                            "SELECT * FROM %s INNER JOIN %s ON %s = %s" +
                                    " INNER JOIN %s ON %s = %s WHERE %s = ? AND %s = FALSE AND (%s < ? OR ? < %s)",
                            DatabaseTables.STOCK.getTableName(), DatabaseTables.BORROW_HISTORY.getTableName(),
                            DatabaseTables.STOCK.ID, DatabaseTables.BORROW_HISTORY.STOCK_ID,
                            DatabaseTables.EDITIONS.getTableName(), DatabaseTables.EDITIONS.ISBN, DatabaseTables.STOCK.ISBN,
                            DatabaseTables.EDITIONS.ISBN, DatabaseTables.BORROW_HISTORY.RETRIEVED,
                            DatabaseTables.BORROW_HISTORY.START, DatabaseTables.BORROW_HISTORY.DUE_TO
                    ),
                    new SetVariable[]{
                            SetVariable.get(isbn),
                            SetVariable.get(start),
                            SetVariable.get(end)
                    }
            );

            return getRows(PhysicalBook.class).stream()
                    .filter(p -> p.edition().isbn().equals(isbn))
                    .filter(p -> !unavailable.contains(p))
                    .toList();

        } catch (SQLException e) {
            Logs.error(e);
            return null;
        }
    }

    public List<BorrowEntry> getBorrowFrom(int userId, boolean retrieved){
        try {
            return fetchEntries(
                    BorrowEntry.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s = ? AND %s = ?",
                            DatabaseTables.BORROW_HISTORY.getTableName(), DatabaseTables.BORROW_HISTORY.RETRIEVED,
                            DatabaseTables.BORROW_HISTORY.USER
                    ),
                    new SetVariable[]{
                            SetVariable.get(retrieved ? 1 : 0),
                            SetVariable.get(userId)
                    }
            );
        } catch (SQLException e) {
            Logs.error(e);
            return null;
        }
    }

    public List<BorrowRequest> getBorrowRequestWithStatus(int userId, BorrowRequest.StatusValues status){
        try {
            return fetchEntries(
                    BorrowRequest.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s = ? AND %s = ?",
                            DatabaseTables.BORROW_REQUEST.getTableName(), DatabaseTables.BORROW_REQUEST.STATUS,
                            DatabaseTables.BORROW_REQUEST.USER
                    ),
                    new SetVariable[]{ SetVariable.get(status.toString()), SetVariable.get(userId) }
            );
        } catch (SQLException e) {
            Logs.error(e);
            return null;
        }
    }

    public boolean hasUserAlreadyAskedToBorrow(String isbn, int userId) {
        try (
                PreparedStatement stmt = prepareStatement(
                        String.format(
                                "SELECT * FROM %s WHERE %s = ? AND %s = ? AND %s = ?",
                                DatabaseTables.BORROW_REQUEST.getTableName(), DatabaseTables.BORROW_REQUEST.ISBN,
                                DatabaseTables.BORROW_REQUEST.STATUS, DatabaseTables.BORROW_REQUEST.USER
                        )
                )
        ){
            stmt.setString(1, isbn);
            stmt.setString(2, BorrowRequest.StatusValues.PENDING.toString());
            stmt.setInt(3, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            Logs.error(e);
            return false;
        }
    }

    public boolean canUserBorrowAnotherBook(User user) {

        // Maybe could be optimised with a count and a cross product...
        List<BorrowRequest> reqs;
        List<BorrowEntry> borrowed;
        try {
            reqs = fetchEntries(
                    BorrowRequest.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s = ?",
                            DatabaseTables.BORROW_REQUEST.getTableName(), DatabaseTables.BORROW_REQUEST.USER
                    ),
                    new SetVariable[]{ SetVariable.get(user.id()) }
            );

            borrowed = fetchEntries(
                    BorrowEntry.class,
                    String.format(
                            "SELECT * FROM %s WHERE %s = ? AND %s = 0",
                            DatabaseTables.BORROW_HISTORY.getTableName(), DatabaseTables.BORROW_HISTORY.USER,
                            DatabaseTables.BORROW_HISTORY.RETRIEVED
                    ),
                    new SetVariable[]{ SetVariable.get(user.id()) }
            );
        } catch (SQLException e) {
            Logs.error(e);
            return false;
        }

        return (reqs.size() + borrowed.size() + 1 <= user.borrowGroup().maxAmount());
    }

    public boolean isUserBlackListed(int userId) {
        try (
                PreparedStatement stmt = prepareStatement(
                        String.format(
                                "SELECT * FROM %s WHERE %s = ? AND %s <= NOW() AND NOW() <= %s",
                                DatabaseTables.BLACKLIST_SANCTION.getTableName(),
                                DatabaseTables.BLACKLIST_SANCTION.USER, DatabaseTables.BLACKLIST_SANCTION.START,
                                DatabaseTables.BLACKLIST_SANCTION.END
                        )
                )
        ){
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            Logs.error(e);
            return false;
        }
    }


    /* INSERTS */

    /**
     * General insert/update row method. The SetVariable's are passed as a list to make its making
     * easier from stream (practical for mapping).
     */
    private int insertOrUpdateRow(String statementToPrepare, List<SetVariable<?>> valuesToInsert){
        try (
                PreparedStatement stmt = prepareStatement(statementToPrepare)
        ){

            for (int i = 0; i < valuesToInsert.size(); i++) {
                valuesToInsert.get(i).set(stmt, i + 1);
            }

            return stmt.executeUpdate();

        } catch (SQLException e) {
            Logs.error(e);
            return -1;
        }
    }

    public int makeBorrowRequest(String isbn, int userId){
        return insertOrUpdateRow(
                String.format(
                        "INSERT INTO %s (%s, %s, %s, %s) VALUES (?, ?, ?, NOW())",
                        DatabaseTables.BORROW_REQUEST.getTableName(), DatabaseTables.BORROW_REQUEST.STATUS,
                        DatabaseTables.BORROW_REQUEST.USER, DatabaseTables.BORROW_REQUEST.ISBN,
                        DatabaseTables.BORROW_REQUEST.SENT_DATE
                ),
                List.of(
                        SetVariable.get(BorrowRequest.StatusValues.PENDING.toString()),
                        SetVariable.get(userId),
                        SetVariable.get(isbn)
                )
        );
    }

    public void acceptBorrowRequest(Date start, Date dueTo, int stockId, int userId){
        insertOrUpdateRow(
                String.format(
                        "INSERT INTO %s (%s, %s, %s, %s, %s) VALUES (?, ?, FALSE, ?, ?)",
                        DatabaseTables.BORROW_HISTORY.getTableName(), DatabaseTables.BORROW_HISTORY.START,
                        DatabaseTables.BORROW_HISTORY.DUE_TO, DatabaseTables.BORROW_HISTORY.RETRIEVED,
                        DatabaseTables.BORROW_HISTORY.STOCK_ID, DatabaseTables.BORROW_HISTORY.USER
                ),
                List.of(
                        SetVariable.get(start),
                        SetVariable.get(dueTo),
                        SetVariable.get(stockId),
                        SetVariable.get(userId)
                )
        );
    }

    public void addSanction(Date start, Date end, String description, int userId){
        insertOrUpdateRow(
                String.format(
                        "INSERT INTO %s (%s, %s, %s, %s) VALUES (?, ?, ?, ?)",
                        DatabaseTables.BLACKLIST_SANCTION.getTableName(),
                        DatabaseTables.BLACKLIST_SANCTION.START, DatabaseTables.BLACKLIST_SANCTION.END,
                        DatabaseTables.BLACKLIST_SANCTION.DESCRIPTION, DatabaseTables.BLACKLIST_SANCTION.USER
                ),
                List.of(
                        SetVariable.get(start),
                        SetVariable.get(end),
                        SetVariable.get(description),
                        SetVariable.get(userId)
                )
        );
    }

    /* UPDATES */
    public <T> void updateSingleColumn(Identifiable<?> identifiable, String column, T newValue){
        SetVariable<?> setVar = SetVariable.getUnknown(newValue);
        SetVariable<?> primaryKey = SetVariable.getUnknown(identifiable.getId());

        if(setVar == null)
            throw new IllegalArgumentException("The value passed has an unsupported type.");

        SqlTable table = DatabaseTables.fromLinkedClass(identifiable.getClass());

        if(table == null)
            throw new IllegalArgumentException("Cannot verify the column name.");

        if(!table.isValidColumn(column))
            throw new IllegalArgumentException("The column name " + column + " is invalid.");

        if(!(table instanceof PrimaryKeyIdentifiedTable))
            throw new IllegalArgumentException("The table " + table + " has no \"primary key\".");

        insertOrUpdateRow(
                String.format(
                        "UPDATE %s SET %s = ? WHERE %s = ? LIMIT 1",
                        table.getTableName(), column, ((PrimaryKeyIdentifiedTable) table).getPrimaryKeyColumn()
                ),
                List.of(setVar, primaryKey)
        );
    }

    public int changeBorrowRequestStatus(int requestId, BorrowRequest.StatusValues status){
        return insertOrUpdateRow(
                String.format(
                        "UPDATE %s SET %s = ? WHERE %s = ? LIMIT 1",
                        DatabaseTables.BORROW_REQUEST.getTableName(), DatabaseTables.BORROW_REQUEST.STATUS,
                        DatabaseTables.BORROW_REQUEST.ID
                ),
                List.of(
                        SetVariable.get(status.toString()),
                        SetVariable.get(requestId)
                )
        );
    }

    /*
     * Return a User object on success, and null on failed login.
     */
    public User login(int id) throws SQLException {
        // login process there, so it becomes easier to move this app to a backend-ed app (centralized db calls)
        return getById(id, User.class);
    }
}
