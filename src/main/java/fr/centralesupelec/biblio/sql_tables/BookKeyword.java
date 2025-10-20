package fr.centralesupelec.biblio.sql_tables;

public class BookKeyword extends SqlTable {
    public final String BOOK;
    public final String KEYWORD;

    public BookKeyword(String tableName, Class<?> linkedClass){
        super(tableName, linkedClass);
        this.BOOK = tableName + ".book";
        this.KEYWORD = tableName + ".keyword";
    }
}
