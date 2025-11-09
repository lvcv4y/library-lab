package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class BorrowRequest extends SqlTable implements PrimaryKeyIdentifiedTable, UserForeignKeyContract {
    public final String ID;
    public final String SENT_DATE;
    public final String STATUS;
    public final String ISBN;
    public final String USER;

    private final List<String> columns;

    public BorrowRequest(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.SENT_DATE = tableName + ".sent_date";
        this.STATUS = tableName + ".status";
        this.ISBN = tableName + ".isbn";
        this.USER = tableName + ".user";

        columns = List.of(ID, SENT_DATE, STATUS, ISBN, USER);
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
