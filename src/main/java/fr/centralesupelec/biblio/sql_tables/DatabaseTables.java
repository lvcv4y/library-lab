package fr.centralesupelec.biblio.sql_tables;

import fr.centralesupelec.biblio.sql_dataclasses.*;

import java.util.HashMap;

// Used as enum (we can't inherit enums sadly).
public class DatabaseTables {
    // Many-to-Many Tables
    public static final BookKeyword BOOK_KEYWORD =  new BookKeyword("book_keyword", null);
    public static final Contributions CONTRIBUTIONS = new Contributions("contributions", null);
    public static final AuthorBook AUTHOR_BOOK = new AuthorBook("author_book", null);

    // Children tables
    public static final BorrowHistory BORROW_HISTORY = new BorrowHistory("borrow_history", BorrowEntry.class);
    public static final BlacklistSanction BLACKLIST_SANCTION = new BlacklistSanction("blacklist_sanction", fr.centralesupelec.biblio.sql_dataclasses.BlacklistSanction.class);
    public static final BorrowRequest BORROW_REQUEST = new BorrowRequest("borrow_request", fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest.class);
    public static final Stock STOCK = new Stock("stock", PhysicalBook.class);

    // Parent tables
    public static final User USERS = new User("user", fr.centralesupelec.biblio.sql_dataclasses.User.class);
    public static final Edition EDITIONS = new Edition("edition", fr.centralesupelec.biblio.sql_dataclasses.Edition.class);
    public static final Book BOOKS = new Book("book", fr.centralesupelec.biblio.sql_dataclasses.Book.class);
    public static final Writer WRITERS = new Writer("writer", fr.centralesupelec.biblio.sql_dataclasses.Writer.class);
    public static final Contributor CONTRIBUTORS = new  Contributor("contributors", fr.centralesupelec.biblio.sql_dataclasses.Contributor.class);
    public static final BorrowGroup BORROW_GROUP = new BorrowGroup("borrow_group", fr.centralesupelec.biblio.sql_dataclasses.BorrowGroup.class);
    public static final AdminPermission ADMIN_PERMISSIONS = new AdminPermission("admin_permission", AdminPermissions.class);
    public static final Keyword KEYWORDS = new Keyword("keyword", String.class);

    private static final HashMap<Class<?>, SqlTable> tableByClass = new HashMap<>();

    static {
        tableByClass.put(BorrowEntry.class, BORROW_HISTORY);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.BlacklistSanction.class, BLACKLIST_SANCTION);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest.class, BORROW_REQUEST);
        tableByClass.put(PhysicalBook.class, STOCK);

        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.User.class, USERS);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.Edition.class, EDITIONS);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.Book.class, BOOKS);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.Writer.class, WRITERS);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.Contributor.class, CONTRIBUTORS);
        tableByClass.put(fr.centralesupelec.biblio.sql_dataclasses.BorrowGroup.class, BORROW_GROUP);
        tableByClass.put(AdminPermissions.class, ADMIN_PERMISSIONS);
        tableByClass.put(String.class, KEYWORDS); // Careful with this one, might introduce bug
    }

    public static SqlTable fromLinkedClass(Class<?> linkedClass) {
        return tableByClass.get(linkedClass);
    }
}
