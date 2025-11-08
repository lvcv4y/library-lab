package fr.centralesupelec.biblio.sql_tables;

import java.util.List;

// We use this class as mother class for all "table" classes.
// There are two "general" classes to prevent initializing the children classes from the parent one
// (might lead to deadlocks in multithreaded environment says IntelliJ).
public abstract class SqlTable {
    private final String tableName;
    private final Class<?> clazz;

    private List<String> columns;

    public SqlTable(String tableName, Class<?> linkedClass) {
        this.tableName = tableName;
        this.clazz = linkedClass;
    }

    public String getTableName() {
        return this.tableName;
    }
    public Class<?> getLinkedClass() {
        return this.clazz;
    }
    public abstract boolean isValidColumn(String col);
}
