package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Writer extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String FIRST_NAME;
    public final String LAST_NAME;
    public final String BIRTHDATE;

    private final List<String> columns;

    public Writer(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.FIRST_NAME = tableName + ".first_name";
        this.LAST_NAME = tableName + ".last_name";
        this.BIRTHDATE = tableName + ".birthdate";

        columns = List.of(ID, FIRST_NAME, LAST_NAME, BIRTHDATE);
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
