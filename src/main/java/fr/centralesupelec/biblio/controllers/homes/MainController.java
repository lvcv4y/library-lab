package fr.centralesupelec.biblio.controllers.homes;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.controllers.searchers.SearchEditionController;
import fr.centralesupelec.biblio.sql_dataclasses.AdminPermissions;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.utils.LocalCache;
import fr.centralesupelec.biblio.utils.Logs;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class MainController extends HomeController {
    @FXML
    private ListView<TabContract> tabMenu;

    @FXML
    private TabPane tabPane;

    @FXML
    private Menu fileMenu;

    @FXML
    private Label welcomeText;

    // Represents the tabs that are openable through the left ListView menu
    private enum OpenableTabs implements TabContract {
        // controllerClass passed will be instantiated with the current MainController instance as a constructor argument.
        // Keep null if ya don't need it.
        // NEW_ITEMS("Nouveautés", false, null, null),
        SEARCH("Rechercher", true, "search-view.fxml", SearchEditionController.class),
        CURRENT_BORROW_REQUESTS("Demandes en cours", false, "current-borrow-requests-view.fxml", null),
        CURRENTLY_BORROWED("Mes emprunts", false, "currently-borrowed-view.fxml", null),
        BORROW_HISTORY("Mes anciennes réservations", false, "borrow-history-view.fxml", null),
        ;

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

    @Override
    @FXML
    protected void initialize(){
        super.initialize();
        User currentUser = LocalCache.currentUser;

        welcomeText.setText(String.format(welcomeText.getText(), currentUser.firstName()));

        // Add admin interface button if admin.
        if(currentUser.permissions() == AdminPermissions.SUPER_ADMIN){
            MenuItem item = new MenuItem("Menu administrateur");
            item.setOnAction(e -> {
                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(LibraryApplication.class.getResource("admin-main-view.fxml"));
                    Parent root1 = fxmlLoader.load();
                    Stage stage = new Stage();
                    stage.initModality(Modality.NONE);
                    stage.initStyle(StageStyle.UNDECORATED); // TODO Maybe change it when styling the app?
                    stage.setTitle("MyBiblio - Admin");
                    stage.setScene(new Scene(root1));
                    stage.show();
                } catch(IOException ex){
                    Popup.error(ex.getMessage());
                }
            });

            fileMenu.getItems().add(item);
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

    @FXML
    private void onClose(){
        /* Known bug:
         * If the admin opens the admin main page, because of the Modality.NONE, they can still close the app
         * and the admin page will still exist.
         *
         * TODO implement callback to close admin before closing main
         */
        Platform.exit();
    }

    @FXML
    private void logOff(){
        // Close main window, and start the login one.
        // Code repetition for window change, TODO factorize in util class

        /* Known bug:
         * If the admin opens the admin main page, because of the Modality.NONE, they can still logoff
         * and the admin page will still exist.
         *
         * TODO implement callback to close admin before closing main
         */

        LocalCache.currentUser = null; // just in case

        try {

            FXMLLoader fxmlLoader = new FXMLLoader(LibraryApplication.class.getResource("login-view.fxml"));
            Parent root1 = fxmlLoader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.UNDECORATED); // TODO Maybe change it when styling the app?
            stage.setTitle("Login");
            stage.setScene(new Scene(root1));
            stage.show();

        } catch (IOException e) {
            Logs.error(e);
            Popup.error("Could not load the login view" + e.getMessage());
        } finally {
            // Staying in this state after an exception is weird... Better close it all.
            ((Stage) welcomeText.getScene().getWindow()).close();
        }
    }
}
