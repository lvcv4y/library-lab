package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Edition extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ISBN;
    public final String EDITOR;
    public final String RELEASE_YEAR;
    public final String BOOK;

    private final List<String> columns;

    public Edition(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ISBN = tableName + ".isbn";
        this.EDITOR = tableName + ".editor";
        this.RELEASE_YEAR = tableName + ".release_year";
        this.BOOK = tableName + ".book";

        columns = List.of(ISBN, EDITOR, RELEASE_YEAR, BOOK);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }

    @Override
    public String getPrimaryKeyColumn() {
        return ISBN;
    }
}
