package fr.centralesupelec.biblio.sql_tables;

public class BorrowHistory extends SqlTable {
    public final String ID;
    public final String START;
    public final String DUE_TO;
    public final String RETRIEVED;
    public final String STOCK_ID;
    public final String USER;

    public BorrowHistory(String tableName, Class<?> linkedClass){
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.START = tableName + ".start";
        this.DUE_TO = tableName + ".due_to";
        this.RETRIEVED = tableName + ".retrieved";
        this.STOCK_ID = tableName + ".stock_id";
        this.USER = tableName + ".user";
    }
}
