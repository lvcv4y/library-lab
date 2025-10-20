package fr.centralesupelec.biblio.sql_tables;

public class BorrowRequest extends SqlTable {
    public final String ID;
    public final String SENT_DATE;
    public final String STATUS;
    public final String ISBN;
    public final String USER;

    public BorrowRequest(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.SENT_DATE = tableName + ".sent_date";
        this.STATUS = tableName + ".status";
        this.ISBN = tableName + ".isbn";
        this.USER = tableName + ".user";
    }
}
