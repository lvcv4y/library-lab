package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.*;
import fr.centralesupelec.biblio.sql_dataclasses.AdminPermissions;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowGroup;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;
import fr.centralesupelec.biblio.utils.DatabaseAPI;

public class UsersBrowserController extends TableBrowserController<User> {

    private record BorrowGroupWrapper(BorrowGroup group) implements ComboBoxSelectable {

        @Override
        public String getLabel() {
            return group.name();
        }

        @Override
        public Object getSqlValue() {
            return group.id();
        }

        // This may need to be changed if borrow group can be created dynamically, just like any enums.
        public final static BorrowGroupWrapper[] values;

        static {
            values = DatabaseAPI.getInstance().getRows(BorrowGroup.class).stream()
                    .map(BorrowGroupWrapper::new)
                    .toArray(BorrowGroupWrapper[]::new);
        }

        public static BorrowGroupWrapper valueOf(int groupId) {
            for (BorrowGroupWrapper wrapper : values) {
                if (wrapper.group.id() == groupId) {
                    return wrapper;
                }
            }

            return null;
        }
    }

    private final static TableColumnContract<User>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(DatabaseTables.USERS.EMAIL, "Email", User::email),
            new SimpleColumnContract<>(DatabaseTables.USERS.FIRST_NAME, "FirstName", User::firstName),
            new SimpleColumnContract<>(DatabaseTables.USERS.LAST_NAME, "LastName", User::lastName),
            new SimpleEnumColumnContract<>(
                    DatabaseTables.USERS.PERMISSION,
                    "Permission",
                    User::permissions, null, true, null, AdminPermissions.values()
            ),
            // new SimpleColumnContract<User>(null, "Groupe d'emprunt", u -> u.borrowGroup().name())
            new SimpleEnumColumnContract<BorrowGroupWrapper, User>(
                    DatabaseTables.USERS.BORROW_GROUP,
                    "Groupe d'emprunt",
                    u -> BorrowGroupWrapper.valueOf(u.borrowGroup().id()),
                    null, true, null, BorrowGroupWrapper.values
            )
    };

    public UsersBrowserController(HomeController homeController){
    }

    @Override
    public TableColumnContract<User>[] getColumns() {
        return columns;
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.USERS;
    }
}
