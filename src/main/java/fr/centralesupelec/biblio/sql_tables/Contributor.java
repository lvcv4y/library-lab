package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Contributor extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String FIRST_NAME;
    public final String LAST_NAME;

    private final List<String> columns;

    public Contributor(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.FIRST_NAME = tableName + ".first_name";
        this.LAST_NAME = tableName + ".last_name";

        columns = List.of(ID, FIRST_NAME, LAST_NAME);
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
