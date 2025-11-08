package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.sql_dataclasses.PhysicalBook;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

import java.util.function.Function;

public class StockBrowserController extends TableBrowserController<PhysicalBook> {

    private enum Columns implements TableColumnContract<PhysicalBook> {
        ISBN(DatabaseTables.STOCK.ISBN, p -> p.edition().isbn(), "Édition (ISBN)"),
        CONDITION(DatabaseTables.STOCK.CONDITION, PhysicalBook::condition, "Condition"),
        ADDITIONAL_INFO(DatabaseTables.STOCK.ADDITIONAL_INFO, PhysicalBook::additional_information, "Info. Additionnel"),
        ;

        private final String columnName;
        private final Function<PhysicalBook, String> propertyFetcher;
        private final String label;

        Columns(String columnName, Function<PhysicalBook, String> propertyFetcher, String label) {
            this.columnName = columnName;
            this.propertyFetcher = propertyFetcher;
            this.label = label;
        }

        @Override
        public String getColumnName() {
            return columnName;
        }

        @Override
        public String getLinkedProperty(PhysicalBook b) {
            return propertyFetcher.apply(b);
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public boolean isSearchable() {
            return true;
        }
    }

    public StockBrowserController(HomeController homeController) {}

    @Override
    public TableColumnContract<PhysicalBook>[] getColumns() {
        return Columns.values();
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.STOCK;
    }
}
