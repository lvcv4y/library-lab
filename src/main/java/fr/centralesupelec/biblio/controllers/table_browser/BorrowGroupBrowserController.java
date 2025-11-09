package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.SimpleColumnContract;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableBrowserController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableColumnContract;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowGroup;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

public class BorrowGroupBrowserController extends TableBrowserController<BorrowGroup> {

    private static final TableColumnContract<BorrowGroup>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(
                    DatabaseTables.BORROW_GROUP.ID,
                    "Identifiant",
                    BorrowGroup::id,
                    TableColumnContract.ColumnType.TEXT // int, so we have to explicit the ColumnType
            ),
            new SimpleColumnContract<>(DatabaseTables.BORROW_GROUP.NAME, "Nom", BorrowGroup::name),
            new SimpleColumnContract<>(
                    DatabaseTables.BORROW_GROUP.MAX_AMOUNT,
                    "Nombre max. d'emprunts simultanés",
                    BorrowGroup::maxAmount,
                    TableColumnContract.ColumnType.TEXT // int, so we have to explicit the ColumnType
            ),
            new SimpleColumnContract<>(
                    DatabaseTables.BORROW_GROUP.MAX_DURATION,
                    "Durée max. d'emprunts (en jours)",
                    BorrowGroup::maxDuration,
                    TableColumnContract.ColumnType.TEXT // int, so we have to explicit the ColumnType
            )
    };

    public  BorrowGroupBrowserController(HomeController ignored) {}

    @Override
    public TableColumnContract<BorrowGroup>[] getColumns() {
        return columns;
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.BORROW_GROUP;
    }
}
