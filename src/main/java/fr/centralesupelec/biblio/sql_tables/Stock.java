package fr.centralesupelec.biblio.sql_tables;

public class Stock extends SqlTable {
    public final String ID;
    public final String ISBN;
    public final String CONDITION;
    public final String ADDITIONAL_INFO;

    public Stock(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.ISBN = tableName + ".isbn";
        this.CONDITION = tableName + ".condition";
        this.ADDITIONAL_INFO = tableName + ".additional_info";
    }
}
