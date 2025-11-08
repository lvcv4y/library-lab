package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class BorrowGroup extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String NAME;
    public final String MAX_AMOUNT;
    public final String MAX_DURATION;

    private final List<String> columns;

    public BorrowGroup(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.NAME = tableName + ".name";
        this.MAX_AMOUNT = tableName + ".max_amount";
        this.MAX_DURATION = tableName + ".max_duration";

        columns = List.of(ID, NAME, MAX_AMOUNT, MAX_DURATION);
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
