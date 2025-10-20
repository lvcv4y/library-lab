package fr.centralesupelec.biblio.sql_tables;

public class Edition extends SqlTable {
    public final String ISBN;
    public final String EDITOR;
    public final String RELEASE_YEAR;
    public final String BOOK;

    public Edition(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ISBN = tableName + ".isbn";
        this.EDITOR = tableName + ".editor";
        this.RELEASE_YEAR = tableName + ".release_year";
        this.BOOK = tableName + ".book";
    }
}
