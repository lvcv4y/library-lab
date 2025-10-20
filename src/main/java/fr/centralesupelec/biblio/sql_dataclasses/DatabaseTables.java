package fr.centralesupelec.biblio.sql_dataclasses;

public enum DatabaseTables {

    // Many-to-many tables. No associated class.
    BOOK_KEYWORD("book_keyword", null),
    CONTRIBUTIONS("contributions", null),
    AUTHOR_BOOK("author_book", null),

    // Children tables
    BORROW_HISTORY("borrow_history", BorrowEntry.class),
    BORROW_REQUESTS("borrow_request", BorrowRequest.class),
    BLACKLIST_SANCTIONS("blacklist_sanction", BlacklistSanction.class),
    STOCK("stock", PhysicalBook.class),

    // Parent tables
    USERS("user", User.class),
    EDITIONS("edition", Edition.class),
    BOOKS("book", Book.class),
    WRITERS("writer", Writer.class),
    CONTRIBUTORS("contributors", Contributor.class),
    BORROW_GROUPS("borrow_group", BorrowGroup.class),
    ADMIN_PERMISSIONS("admin_permission", AdminPermissions.class),
    KEYWORDS("keyword", String.class);  // No dedicated type, that's just a string alright.

    private final String sqlName;
    private final Class<?> linkedClass;
    DatabaseTables(String sqlName, Class<?> linkedClass) {
        this.sqlName = sqlName;
        this.linkedClass = linkedClass;
    }

    public String getSqlName() {
        return this.sqlName;
    }

    public Class<?> getLinkedClass() {
        return this.linkedClass;
    }

    public static DatabaseTables fromSqlName(String sqlName){

        for(DatabaseTables table : DatabaseTables.values()){
            if(table.getSqlName().equals(sqlName))
                return table;
        }

        return null;
    }

    public static DatabaseTables fromLinkedClass(Class<?> linkedClass){


        for(DatabaseTables table : DatabaseTables.values()){

            if(table.getLinkedClass() == null)
                continue;

            if(table.getLinkedClass().equals(linkedClass))
                return table;
        }

        return null;
    }
}
