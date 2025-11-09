package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.SimpleColumnContract;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableBrowserController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.TableColumnContract;
import fr.centralesupelec.biblio.sql_dataclasses.PhysicalBook;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;

public class StockBrowserController extends TableBrowserController<PhysicalBook> {

    private static final TableColumnContract<PhysicalBook>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<PhysicalBook>(DatabaseTables.STOCK.ID, "Identifiant du livre", p -> p.id().toString()), // Int, so we have to precise text
            new SimpleColumnContract<PhysicalBook>(DatabaseTables.STOCK.ISBN, "Édition (ISBN)", p -> p.edition().isbn()),
            new SimpleColumnContract<>(DatabaseTables.STOCK.ADDITIONAL_INFO, "Info. Additionnel", PhysicalBook::additional_information),
            new SimpleColumnContract<>(DatabaseTables.STOCK.CONDITION, "Condition", PhysicalBook::condition),
    };

    public StockBrowserController(HomeController homeController) {
    }

    @Override
    public TableColumnContract<PhysicalBook>[] getColumns() {
        return columns;
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.STOCK;
    }
}
