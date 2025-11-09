package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.sql_dataclasses.BlacklistSanction;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowEntry;
import fr.centralesupelec.biblio.sql_tables.BorrowHistory;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

public class BorrowHistoryBrowserController extends TableBrowserController<BorrowEntry> {

    public BorrowHistoryBrowserController(HomeController homeController) {}

    private static final TableColumnContract<BorrowEntry>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(null, "Utilisateur", be -> be.borrower().email(), TableColumnContract.ColumnType.TEXT, true, s -> db.searchByUser(BorrowEntry.class, s)),
            new SimpleColumnContract<>(DatabaseTables.BORROW_HISTORY.START, "Début de l'emprunt", BorrowEntry::startAt, TableColumnContract.ColumnType.DATE),
            new SimpleColumnContract<>(DatabaseTables.BORROW_HISTORY.DUE_TO, "Fin de l'emprunt", BorrowEntry::dueTo, TableColumnContract.ColumnType.DATE),
            new SimpleColumnContract<BorrowEntry>(null, "Statut de l'emprunt", be -> be.retrieved() ? "Récupéré" : "En cours"),
    };

    @Override
    public TableColumnContract<BorrowEntry>[] getColumns() {
        return columns;
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.BORROW_HISTORY;
    }
}
