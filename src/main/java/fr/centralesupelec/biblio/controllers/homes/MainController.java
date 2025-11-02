package fr.centralesupelec.biblio.controllers.homes;

import fr.centralesupelec.biblio.controllers.searchers.SearchEditionController;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class MainController extends parentController {
    @FXML
    private ListView<TabContract> tabMenu;

    @FXML
    private TabPane tabPane;

    // Represents the tabs that are openable through the left ListView menu
    private enum OpenableTabs implements TabContract {
        // controllerClass passed will be instantiated with the current MainController instance as a constructor argument.
        // Keep null if ya don't need it.
        NEW_ITEMS("Nouveautés", false, null, null),
        SEARCH("Rechercher", true, "search-view.fxml", SearchEditionController.class),
        BORROW_HISTORY("Mes anciennes réservations", false, "borrow-history-view.fxml", null),
        CURRENT_BORROW_REQUESTS("Demandes en cours", false, "current-borrow-requests-view.fxml", null),;

        private final String visibleName;
        private final boolean multipleTabs;
        private final String viewAppPath;
        private final Class<?> controllerClass;
        OpenableTabs(String name, boolean multipleTabs, String viewAppPath, Class<?> controllerClass) {
            this.visibleName = name;
            this.multipleTabs = multipleTabs;
            this.viewAppPath = viewAppPath;
            this.controllerClass = controllerClass;
        }

        public String getVisibleName() {
            return this.visibleName;
        }

        public boolean canBeOpenedMultipleTimes(){
            return this.multipleTabs;
        }

        public String getViewPath() {
            return viewAppPath;
        }

        public Class<?> getControllerClass() {
            return controllerClass;
        }

        @Override
        public String toString() {
            return this.visibleName;
        }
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
        return OpenableTabs.values();
    }

    @Override
    protected void addNewTab(TabContract tab, Node tabContent){
        Tab newTab = new Tab(tab.getVisibleName(), tabContent);
        tabPane.getTabs().add(newTab);
        tabPane.getSelectionModel().select(newTab);
    }
}
