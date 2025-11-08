package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class AuthorBook extends SqlTable {
    public final String WRITER;
    public final String BOOK;

    private final List<String> columns;

    public AuthorBook(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.WRITER = tableName + ".writer";
        this.BOOK = tableName + ".book";

        this.columns = List.of(WRITER, BOOK);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }
}
