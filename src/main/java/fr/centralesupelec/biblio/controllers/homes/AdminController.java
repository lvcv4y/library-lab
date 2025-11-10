package fr.centralesupelec.biblio.controllers.homes;

import fr.centralesupelec.biblio.controllers.table_browser.*;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * This is widely inspired by the main page (I'm a very bad UX/UI designer).
 * I could've created a TabHomeController, still abstract but with things related to
 * adding newTab's already implemented.
 * But tbh this code recycling seems more caused by the re-use of the main-view design than
 * hierarchical relations.
 * Anyway that'd be a bit overcomplicated for our use case.
 */
public class AdminController extends HomeController {

    private enum AdminTabs implements TabContract {
        BORROW_REQUEST_MANAGEMENT("Demande d'emprunts", false, null, "admin-borrow-request-management.fxml"),
        SANCTIONS("Sanctions", true, SanctionBrowserController.class, "basic-table-view.fxml"),
        STOCK("Gestion des livres", true, StockBrowserController.class, "basic-table-view.fxml"),
        BORROW_GROUPS("Groupes d'emprunts", true, BorrowGroupBrowserController.class, "basic-table-view.fxml"),
        BORROW_HISTORY("Historique des emprunts", true, BorrowHistoryBrowserController.class, "basic-table-view.fxml"),
        USERS("Utilisateurs", true, UsersBrowserController.class, "basic-table-view.fxml"),
        ;

        private final String visibleName;
        private final boolean multipleTabs;
        private final String viewAppPath;
        private final Class<?> controllerClass;

        AdminTabs(String visibleName, boolean multipleTabs, Class<?> controllerClass, String viewAppPath) {
            this.visibleName = visibleName;
            this.multipleTabs = multipleTabs;
            this.controllerClass = controllerClass;
            this.viewAppPath = viewAppPath;
        }

        @Override
        public String getViewPath() {
            return viewAppPath;
        }

        @Override
        public String getVisibleName() {
            return visibleName;
        }

        @Override
        public String toString() {
            return visibleName;
        }

        @Override
        public Class<?> getControllerClass() {
            return controllerClass;
        }

        @Override
        public boolean canBeOpenedMultipleTimes() {
            return multipleTabs; // can always be useful when exploring databases
        }
    }

    @FXML
    private ListView<TabContract> tabMenu;

    @FXML
    private TabPane tabPane;

    private final Stage parentStage;
    public AdminController(Stage parentStage) {
        this.parentStage = parentStage;
    }

    @Override
    @FXML
    protected void initialize(){
        super.initialize();
        parentStage.showingProperty().addListener((observable, oldValue, newValue) -> {
            if(!newValue) ((Stage) tabPane.getScene().getWindow()).close();
        });
    }

    @FXML
    public void onListClicked(MouseEvent mouseEvent) {

        // Only capture double click
        if(mouseEvent.getButton() != MouseButton.PRIMARY || mouseEvent.getClickCount() != 2) return;

        super.onTabSelection(tabMenu.getSelectionModel().getSelectedItem());
    }

    @Override
    protected ObservableList<TabContract> getTabSelector() {
        return tabMenu.getItems();
    }

    @Override
    protected TabContract[] getTabValues() {
        return AdminTabs.values();
    }

    @Override
    protected void addNewTab(TabContract tab, Node content) {
        Tab newTab = new Tab(tab.getVisibleName(), content);
        tabPane.getTabs().add(newTab);
        tabPane.getSelectionModel().select(newTab);
    }
}
