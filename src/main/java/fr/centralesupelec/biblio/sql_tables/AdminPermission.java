package fr.centralesupelec.biblio.sql_tables;

public class AdminPermission extends SqlTable {
    public final String ID;
    public final String NAME;
    public final String DESCRIPTION;

    public AdminPermission(String tableName, Class<?> linkedClass){
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.NAME = tableName + ".name";
        this.DESCRIPTION = tableName + ".description";
    }
}
