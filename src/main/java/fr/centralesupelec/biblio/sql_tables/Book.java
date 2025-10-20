package fr.centralesupelec.biblio.sql_tables;

public class Book extends SqlTable {
    public final String ID;
    public final String TITLE;
    public final String FIRST_RELEASE_YEAR;

    public Book(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.TITLE = tableName + ".title";
        this.FIRST_RELEASE_YEAR = tableName + ".first_release_year";
    }
}
