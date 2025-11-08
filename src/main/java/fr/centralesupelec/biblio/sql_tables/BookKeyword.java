package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class BookKeyword extends SqlTable {
    public final String BOOK;
    public final String KEYWORD;

    private final List<String> columns;

    public BookKeyword(String tableName, Class<?> linkedClass){
        super(tableName, linkedClass);
        this.BOOK = tableName + ".book";
        this.KEYWORD = tableName + ".keyword";

        columns = List.of(BOOK, KEYWORD);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }
}
