package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.utils.Logs;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class MainController {
    @FXML
    private ListView<OpenableTabs> tabMenu;

    // Represents the tabs that are openable through the left ListView menu
    private enum OpenableTabs {
        NEW_ITEMS("Nouveautés", false),
        SEARCH("Rechercher", true);


        private final String visibleName;
        private final boolean multipleTabs;
        OpenableTabs(String name, boolean multipleTabs) {
            this.visibleName = name;
            this.multipleTabs = multipleTabs;
        }

        public String getVisibleName() {
            return this.visibleName;
        }

        public boolean canBeOpenedMultipleTimes(){
            return this.multipleTabs;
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
    }
}
