package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.SimpleColumnContract;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableBrowserController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableColumnContract;
import fr.centralesupelec.biblio.sql_dataclasses.BlacklistSanction;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

import java.util.List;
import java.util.function.Function;

public class SanctionBrowserController extends TableBrowserController<BlacklistSanction> {

    private enum Columns implements TableColumnContract<BlacklistSanction> {

        USER(null, s -> s.user().email(), "Utilisateur", ColumnType.TEXT, true, s -> db.searchByUser(BlacklistSanction.class, s)),
        DESCRIPTION(DatabaseTables.BLACKLIST_SANCTION.DESCRIPTION, BlacklistSanction::description, "Description", ColumnType.TEXT, true, null),
        START(DatabaseTables.BLACKLIST_SANCTION.START, BlacklistSanction::start, "Début de la sanction", ColumnType.DATE, false, null),
        END(DatabaseTables.BLACKLIST_SANCTION.END, BlacklistSanction::end, "Fin de la sanction", ColumnType.DATE, false, null),
        ;

        private final String columnName;
        private final Function<BlacklistSanction, ?> propertyFetcher;
        private final String label;
        private final ColumnType type;
        private final boolean isSearchable;
        private final Function<String, List<BlacklistSanction>> search;

        Columns(String columnName, Function<BlacklistSanction, ?> propertyFetcher,
                String label, ColumnType type, boolean searchable, Function<String, List<BlacklistSanction>> search) {
            this.columnName = columnName;
            this.propertyFetcher = propertyFetcher;
            this.label = label;
            this.type = type;
            this.isSearchable = searchable;
            this.search = search;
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

        @Override
        public List<BlacklistSanction> search(Class<BlacklistSanction> clazz, String searchString) {
            if(search == null)
                return TableColumnContract.super.search(clazz, searchString);

            return search.apply(searchString);
        }
    }

    private static final TableColumnContract<BlacklistSanction>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(null, "Utilisateur", s -> s.user().email(), TableColumnContract.ColumnType.TEXT, true, s -> db.searchByUser(BlacklistSanction.class, s)),
            new SimpleColumnContract<>(DatabaseTables.BLACKLIST_SANCTION.DESCRIPTION, "Description", BlacklistSanction::description),
            new SimpleColumnContract<>(DatabaseTables.BLACKLIST_SANCTION.START, "Début de la sanction", BlacklistSanction::start, TableColumnContract.ColumnType.DATE),
            new SimpleColumnContract<>(DatabaseTables.BLACKLIST_SANCTION.END, "Fin de la sanction", BlacklistSanction::end, TableColumnContract.ColumnType.DATE),
    };

    public SanctionBrowserController(HomeController homeController) {}

    @Override
    public TableColumnContract<BlacklistSanction>[] getColumns() {
        return columns;
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.BLACKLIST_SANCTION;
    }
}
