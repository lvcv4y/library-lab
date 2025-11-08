package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Contributions extends SqlTable {
    public final String CONTRIBUTOR;
    public final String ISBN;

    private final List<String> columns;

    public Contributions(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.CONTRIBUTOR = tableName + ".contributor";
        this.ISBN = tableName + ".isbn";

        columns = List.of(CONTRIBUTOR, ISBN);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }
}
