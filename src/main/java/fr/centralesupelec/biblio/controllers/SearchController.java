package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Logs;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.sql.SQLException;

public class SearchController {

    private enum SearchTypes {
        BY_TITLE("Titre", "Rechercher un titre..."),
        BY_AUTHOR("Auteur·e", "Rechercher un·e auteur·e..."),
        BY_EDITION("Édition (ISBN)", "978XXXXXXXXXX");

        private final String label;
        private final String prompt;
        SearchTypes(String label, String prompt) {
            this.label = label;
            this.prompt = prompt;
        }

        public String getLabel() {
            return label;
        }

        public String getPrompt() {
            return prompt;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    @FXML
    private TextField searchField;

    @FXML
    private ChoiceBox<SearchTypes> searchTypeChoiceBox;

    @FXML
    private Button searchButton;

    @FXML
    private TilePane resultPane;

    private SearchTypes currentSearchType;
    private final MainController mainController;
    public SearchController(MainController parentMainController) {
        this.mainController = parentMainController;
        this.currentSearchType = SearchTypes.BY_TITLE;
    }

    @FXML
    private void initialize() throws IOException, SQLException {
        // Initialize Search Options
        for (SearchTypes searchType : SearchTypes.values()) {
            searchTypeChoiceBox.getItems().add(searchType);
        }

        // Default one
        searchTypeChoiceBox.getSelectionModel().select(currentSearchType);
        searchField.setPromptText(currentSearchType.getPrompt());

        FXMLLoader fxmlLoader1 = new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
        Edition edition = DatabaseAPI.getInstance().getById("9780553293357");
        fxmlLoader1.setController(new BookTileController(edition));
        Parent root1 = fxmlLoader1.load();

        root1.setOnMouseClicked(event -> {
           if(event.getClickCount() < 2) {
               FXMLLoader fxmlLoader2 = new FXMLLoader(LibraryApplication.class.getResource("edition-view.fxml"));
               fxmlLoader2.setController(new EditionViewController(edition));
               Node tabContent;
               try {
                   tabContent = fxmlLoader2.load();
                   mainController.addNewTab("Détails - " + edition.book().title(), tabContent, true);
               } catch (IOException e) {
                   Logs.error(e);
                   Popup.error("Impossible d'ouvrir la page d'information du livre: " + e.getMessage());
               }
           }
        });

        FXMLLoader fxmlLoader2 = new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
        Parent root2 = fxmlLoader2.load();

        FXMLLoader fxmlLoader3 = new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
        Parent root3 = fxmlLoader3.load();
        resultPane.getChildren().addAll(root1, root2, root3);
    }

    public void onSearchTypeChoiceBoxAction(ActionEvent actionEvent) {
        currentSearchType = searchTypeChoiceBox.getSelectionModel().getSelectedItem();
        searchField.setPromptText(currentSearchType.getPrompt());
    }
}
