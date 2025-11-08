package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.sql_dataclasses.BlacklistSanction;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

import java.util.function.Function;

public class SanctionBrowserController extends TableBrowserController<BlacklistSanction> {

    private enum Columns implements TableColumnContract<BlacklistSanction> {

        USER(null, s -> s.user().email(), "Utilisateur", ColumnType.TEXT, true),
        DESCRIPTION(DatabaseTables.BLACKLIST_SANCTION.DESCRIPTION, BlacklistSanction::description, "Description", ColumnType.TEXT, true),
        START(DatabaseTables.BLACKLIST_SANCTION.START, BlacklistSanction::start, "Début de la sanction", ColumnType.DATE, false),
        END(DatabaseTables.BLACKLIST_SANCTION.END, BlacklistSanction::end, "Fin de la sanction", ColumnType.DATE, false),
        ;

        private final String columnName;
        private final Function<BlacklistSanction, ?> propertyFetcher;
        private final String label;
        private final ColumnType type;
        private final boolean isSearchable;

        Columns(String columnName, Function<BlacklistSanction, ?> propertyFetcher, String label, ColumnType type, boolean searchable) {
            this.columnName = columnName;
            this.propertyFetcher = propertyFetcher;
            this.label = label;
            this.type = type;
            this.isSearchable = searchable;
        }

        @Override
        public String getColumnName() {
            return columnName;
        }

        @Override
        public Object getLinkedProperty(BlacklistSanction b) {
            return propertyFetcher.apply(b);
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public ColumnType getType() {
            return type;
        }

        @Override
        public boolean isSearchable() {
            return isSearchable;
        }
    }

    public SanctionBrowserController(HomeController homeController) {}

    @Override
    public TableColumnContract<BlacklistSanction>[] getColumns() {
        return Columns.values();
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.BLACKLIST_SANCTION;
    }
}
