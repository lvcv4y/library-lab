package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Keyword extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String WORD;

    private final List<String> columns;

    public Keyword(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.WORD = tableName + ".word";

        columns = List.of(ID, WORD);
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
