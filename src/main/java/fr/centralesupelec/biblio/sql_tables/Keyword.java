package fr.centralesupelec.biblio.sql_tables;

public class Keyword extends SqlTable {
    public final String ID;
    public final String WORD;

    public Keyword(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.WORD = tableName + ".word";
    }
}
