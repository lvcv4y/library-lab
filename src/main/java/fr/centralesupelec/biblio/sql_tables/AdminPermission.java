package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class AdminPermission extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String NAME;
    public final String DESCRIPTION;

    private final List<String> columns;

    public AdminPermission(String tableName, Class<?> linkedClass){
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.NAME = tableName + ".name";
        this.DESCRIPTION = tableName + ".description";

        this.columns = List.of(ID, NAME, DESCRIPTION);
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
