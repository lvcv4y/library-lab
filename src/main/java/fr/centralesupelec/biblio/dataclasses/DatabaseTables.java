package fr.centralesupelec.biblio.dataclasses;

public enum DatabaseTables {

    // Many-to-many tables
    BOOK_KEYWORD("book_keyword"),
    CONTRIBUTIONS("contributions"),
    AUTHOR_BOOK("author_book"),

    // Children tables
    BORROW_HISTORY("borrow_history"),
    BORROW_REQUESTS("borrow_request"),
    BLACKLIST_SANCTIONS("blacklist_sanction"),
    STOCK("stock"),

    // Parent tables
    USERS("user"),
    EDITIONS("edition"),
    BOOKS("book"),
    WRITERS("writer"),
    CONTRIBUTORS("contributors"),
    BORROW_GROUPS("borrow_group"),
    ADMIN_PERMISSIONS("admin_permission"),
    KEYWORDS("keyword");

    private final String sqlName;
    DatabaseTables(String sqlName){
        this.sqlName = sqlName;
    }

    public String getSqlName() {
        return sqlName;
    }

    public static DatabaseTables fromSqlName(String sqlName){

        for(DatabaseTables table : DatabaseTables.values()){
            if(table.getSqlName().equals(sqlName))
                return table;
        }

        return null;
    }
}
