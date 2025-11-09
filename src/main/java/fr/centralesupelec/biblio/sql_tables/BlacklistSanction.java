package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

public class BlacklistSanction extends SqlTable implements PrimaryKeyIdentifiedTable, UserForeignKeyContract {
    public final String ID;
    public final String START;
    public final String END;
    public final String DESCRIPTION;
    public final String USER;

    private final List<String> columns;

    public BlacklistSanction(String tableName, Class<?> linkedClass) {
        super(tableName, linkedClass);
        this.ID = tableName + ".id";
        this.START = tableName + ".start";
        this.END = tableName + ".end";
        this.DESCRIPTION = tableName + ".description";
        this.USER = tableName + ".user";

        columns = List.of(ID, START,  END, DESCRIPTION, USER);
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
