package fr.centralesupelec.biblio.sql_tables;

import java.util.ArrayList;
import java.util.List;

public class BorrowHistory extends SqlTable implements PrimaryKeyIdentifiedTable, UserForeignKeyContract {
    public final String ID;
    public final String START;
    public final String DUE_TO;
    public final String RETRIEVED;
    public final String STOCK_ID;
    public final String USER;

    private final List<String> columns;

    public BorrowHistory(String tableName, Class<?> linkedClass){
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.START = tableName + ".start";
        this.DUE_TO = tableName + ".due_to";
        this.RETRIEVED = tableName + ".retrieved";
        this.STOCK_ID = tableName + ".stock_id";
        this.USER = tableName + ".user";

        columns = List.of(ID, START, DUE_TO, RETRIEVED, STOCK_ID, USER);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }

    @Override
    public String getPrimaryKeyColumn() {
        return ID;
    }

    @Override
    public String getUserForeignKeyColumn() {
        return USER;
    }
}
