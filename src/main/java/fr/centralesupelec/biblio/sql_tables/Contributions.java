package fr.centralesupelec.biblio.sql_tables;

public class Contributions extends SqlTable {
    public final String CONTRIBUTOR;
    public final String ISBN;

    public Contributions(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.CONTRIBUTOR = tableName + ".contributor";
        this.ISBN = tableName + ".isbn";
    }
}
