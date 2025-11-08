package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Book extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String TITLE;
    public final String FIRST_RELEASE_YEAR;

    private final List<String> columns;

    public Book(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.TITLE = tableName + ".title";
        this.FIRST_RELEASE_YEAR = tableName + ".first_release_year";

        columns = List.of(ID, TITLE, FIRST_RELEASE_YEAR);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }

    @Override
    public String getPrimaryKeyColumn() {
        return ID;
    }
}
