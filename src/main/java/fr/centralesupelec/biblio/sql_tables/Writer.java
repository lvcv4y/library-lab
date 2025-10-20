package fr.centralesupelec.biblio.sql_tables;

public class Writer extends SqlTable {
    public final String ID;
    public final String FIRST_NAME;
    public final String LAST_NAME;
    public final String BIRTHDATE;

    public Writer(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.FIRST_NAME = tableName + ".first_name";
        this.LAST_NAME = tableName + ".last_name";
        this.BIRTHDATE = tableName + ".birthdate";
    }
}
