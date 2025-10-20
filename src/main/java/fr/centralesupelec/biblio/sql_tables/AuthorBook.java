package fr.centralesupelec.biblio.sql_tables;

public class AuthorBook extends SqlTable {
    public final String WRITER;
    public final String BOOK;

    public AuthorBook(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.WRITER = tableName + ".writer";
        this.BOOK = tableName + ".book";
    }
}
