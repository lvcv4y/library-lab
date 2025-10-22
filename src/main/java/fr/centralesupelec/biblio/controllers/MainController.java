package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.utils.Logs;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.util.Arrays;

public class MainController {
    @FXML
    private ListView<OpenableTabs> tabMenu;

    @FXML
    private TabPane tabPane;

    // Represents the tabs that are openable through the left ListView menu
    private enum OpenableTabs {
        NEW_ITEMS("Nouveautés", false, null),
        SEARCH("Rechercher", true, "search-view.fxml");


        private final String visibleName;
        private final boolean multipleTabs;
        private final String viewAppPath;
        OpenableTabs(String name, boolean multipleTabs, String viewAppPath) {
            this.visibleName = name;
            this.multipleTabs = multipleTabs;
            this.viewAppPath = viewAppPath;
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

        @Override
        public String toString() {
            return this.visibleName;
        }
    }

    @FXML
    private void initialize() {
        tabMenu.getItems().clear();
        for (OpenableTabs tab : OpenableTabs.values()) {
            tabMenu.getItems().add(tab);
        }
    }

    public void onListClicked(MouseEvent mouseEvent) {

        // Only capture double click
        if(mouseEvent.getButton() != MouseButton.PRIMARY || mouseEvent.getClickCount() != 2) return;

        OpenableTabs selectedTab = tabMenu.getSelectionModel().getSelectedItem();
        Logs.info("Selected tab: " + selectedTab);

        /* TODO
         *  for now, we just create a new tab every time one is requested.
         *  In the future, we might want to check the opened tab, check if one of the same kind exists
         *  And just switch to it, if selectTab.canBeOpenedMultipleTimes() is false.
         */

        // Create and add the requested tab

        if (selectedTab.getViewPath() == null) return; // Yet, undefined resource

        FXMLLoader fxmlLoader = new FXMLLoader(LibraryApplication.class.getResource(selectedTab.getViewPath()));

        Node newTabContent;
        try {
            newTabContent = fxmlLoader.load();
        } catch (IOException e) {
            Popup.error("Failed to load FXML: " + e.getMessage());
            Logs.error(Arrays.toString(e.getStackTrace()));
            return;
        }

        Tab newTab = new Tab(selectedTab.getVisibleName(),  newTabContent);
        tabPane.getTabs().add(newTab);
        tabPane.getSelectionModel().select(newTab);
    }
}
