package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.SimpleColumnContract;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.SimpleEnumColumnContract;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableBrowserController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableColumnContract;
import fr.centralesupelec.biblio.sql_dataclasses.AdminPermissions;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

public class UsersBrowserController extends TableBrowserController<User> {

    private final static TableColumnContract<User>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(DatabaseTables.USERS.EMAIL, "Email", User::email),
            new SimpleColumnContract<>(DatabaseTables.USERS.FIRST_NAME, "FirstName", User::firstName),
            new SimpleColumnContract<>(DatabaseTables.USERS.LAST_NAME, "LastName", User::lastName),
            new SimpleEnumColumnContract<>(
                    DatabaseTables.USERS.PERMISSION,
                    "Permission",
                    User::permissions, null, true, null, AdminPermissions.values()
            ),
            new SimpleColumnContract<User>(null, "Groupe d'emprunt", u -> u.borrowGroup().name())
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
