package fr.centralesupelec.biblio.sql_tables;

public class BorrowGroup extends SqlTable {
    public final String ID;
    public final String NAME;
    public final String MAX_AMOUNT;
    public final String MAX_DURATION;

    public BorrowGroup(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.NAME = tableName + ".name";
        this.MAX_AMOUNT = tableName + ".max_amount";
        this.MAX_DURATION = tableName + ".max_duration";
    }
}
