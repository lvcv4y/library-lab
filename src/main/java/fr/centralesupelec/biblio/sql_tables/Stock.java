package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class Stock extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String ISBN;
    public final String CONDITION;
    public final String ADDITIONAL_INFO;

    private final List<String> columns;

    public Stock(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.ISBN = tableName + ".isbn";
        this.CONDITION = tableName + ".condition";
        this.ADDITIONAL_INFO = tableName + ".additional_info";

        columns = List.of(ID, ISBN, CONDITION, ADDITIONAL_INFO);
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
