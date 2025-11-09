package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.*;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowEntry;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

public class BorrowHistoryBrowserController extends TableBrowserController<BorrowEntry> {


    private enum RetrievedStatus implements ComboBoxSelectable {
        RETRIEVED(1, "Récupéré"), NOT_RETRIEVED(0, "Non Récupéré"),
        ;

        private final Integer value;
        private final String label;
        RetrievedStatus(Integer value, String label) {
            this.value = value;
            this.label = label;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public Object getSqlValue() {
            return this.value;
        }
    }

    public BorrowHistoryBrowserController(HomeController homeController) {}

    private static final TableColumnContract<BorrowEntry>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(null, "Utilisateur", be -> be.borrower().email(), TableColumnContract.ColumnType.TEXT, true, s -> db.searchByUser(BorrowEntry.class, s)),
            new SimpleColumnContract<>(DatabaseTables.BORROW_HISTORY.START, "Début de l'emprunt", BorrowEntry::startAt, TableColumnContract.ColumnType.DATE),
            new SimpleColumnContract<>(DatabaseTables.BORROW_HISTORY.DUE_TO, "Fin de l'emprunt", BorrowEntry::dueTo, TableColumnContract.ColumnType.DATE),
            new SimpleEnumColumnContract<RetrievedStatus, BorrowEntry>(
                    DatabaseTables.BORROW_HISTORY.RETRIEVED,
                    "Status de l'emprunt",
                    be -> be.retrieved() ? RetrievedStatus.RETRIEVED : RetrievedStatus.NOT_RETRIEVED,
                    null, false, null, RetrievedStatus.values()
            ),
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
