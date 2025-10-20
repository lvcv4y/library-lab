package fr.centralesupelec.biblio.sql_tables;

public class BlacklistSanction extends SqlTable {
    public final String ID;
    public final String START;
    public final String END;
    public final String DESCRIPTION;
    public final String USER;

    public BlacklistSanction(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.START = tableName + ".start";
        this.END = tableName + ".end";
        this.DESCRIPTION = tableName + ".description";
        this.USER = tableName + ".user";
    }
}
