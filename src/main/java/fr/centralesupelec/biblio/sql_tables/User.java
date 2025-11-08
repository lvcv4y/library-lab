package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class User extends SqlTable implements PrimaryKeyIdentifiedTable {
    public final String ID;
    public final String EMAIL;
    public final String FIRST_NAME;
    public final String LAST_NAME;
    public final String PASSWORD;
    public final String PERMISSION;
    public final String BORROW_GROUP;

    private final List<String> columns;

    public User(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.EMAIL = tableName + ".email";
        this.FIRST_NAME = tableName + ".first_name";
        this.LAST_NAME = tableName + ".last_name";
        this.PASSWORD = tableName + ".password";
        this.PERMISSION = tableName + ".permission";
        this.BORROW_GROUP = tableName + ".borrow_group";

        columns = List.of(ID, EMAIL, FIRST_NAME, LAST_NAME, PASSWORD, PERMISSION, BORROW_GROUP);
    }

    @Override
    public boolean isValidColumn(String col) {
        return columns.contains(col);
    }

    @Override
    public String getPrimaryKeyColumn() {
        return ID;
    }
}
