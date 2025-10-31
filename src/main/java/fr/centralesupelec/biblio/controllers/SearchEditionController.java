package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.controllers.edition_tiles.BookTileController;
import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Logs;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.util.List;

public class SearchEditionController extends SearchController<Edition> {

    private enum SearchTypes {
        BY_TITLE("Titre", "Rechercher un titre..."),
        BY_AUTHOR("Auteur·e", "Rechercher un·e auteur·e..."),
        BY_EDITION("Édition (ISBN)", "978XXXXXXXXXX"),
        BY_KEYWORDS("Mots-clefs", "Fantaisie, Science-Fiction,...");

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
    private final static DatabaseAPI db = DatabaseAPI.getInstance();  // Static because it's a singleton

    public SearchEditionController(MainController parentMainController) {
        super("book-tile.fxml");
        this.mainController = parentMainController;
        this.currentSearchType = SearchTypes.BY_TITLE;
    }

    @Override
    @FXML
    protected void initialize() {
        super.initialize();
        // Initialize Search Options
        for (SearchTypes searchType : SearchTypes.values()) {
            searchTypeChoiceBox.getItems().add(searchType);
        }

        // Default one
        searchTypeChoiceBox.getSelectionModel().select(currentSearchType);
        searchField.setPromptText(currentSearchType.getPrompt());

        /*searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue.isEmpty()) return; // TODO sets default value? (= newest books?)
            SearchTypes searchType = searchTypeChoiceBox.getSelectionModel().getSelectedItem();
            List<Edition> editionsToLoad = switch (searchType){
                case BY_TITLE -> db.searchByTitle(newValue);
                case BY_EDITION -> db.searchByEdition(newValue);
                case BY_AUTHOR -> db.searchByAuthor(newValue);
                case BY_KEYWORDS ->  db.searchByKeyword(newValue);
                default -> null; // Just in case
            };

            if(editionsToLoad != null)
                loadEditions(editionsToLoad);
        });*/
    }

    @Override
    protected List<Edition> search(String searchTerm) {
        SearchTypes searchType = searchTypeChoiceBox.getSelectionModel().getSelectedItem();
        return switch (searchType){
            case BY_TITLE -> db.searchByTitle(searchTerm);
            case BY_EDITION -> db.searchByEdition(searchTerm);
            case BY_AUTHOR -> db.searchByAuthor(searchTerm);
            case BY_KEYWORDS ->  db.searchByKeyword(searchTerm);
            default -> null; // Just in case
        };
    }

    @Override
    protected ObservableList<Node> getObservableList() {
        return resultPane.getChildren();
    }

    @Override
    protected Object getController(Edition e) {
        return new BookTileController(e);
    }

    @Override
    protected TextField getSearchTextField() {
        return searchField;
    }

    /*public void loadEditions(List<Edition> editions){
        resultPane.getChildren().clear();

        for (Edition edition : editions) {
            Node tile;
            FXMLLoader tileLoader =  new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
            tileLoader.setController(new BookTileController(edition));

            try {
                tile = tileLoader.load();
            } catch (IOException e) {
                Logs.error(e);
                Popup.error("Impossible de charger l'affichage d'un livre : " + e.getMessage());
                continue;
            }

            tile.setOnMouseClicked(event -> {
                if(event.getClickCount() < 2) return;

                Node tabContent;
                FXMLLoader contentLoader =  new FXMLLoader(LibraryApplication.class.getResource("edition-view.fxml"));
                contentLoader.setController(new EditionViewController(edition));

                try {
                    tabContent = contentLoader.load();
                    mainController.addNewTab("Détails - " + edition.book().title(), tabContent, true);
                } catch (IOException e) {
                    Logs.error(e);
                    Popup.error("Impossible d'ouvrir la page d'information du livre : " + e.getMessage());
                }
            });

            resultPane.getChildren().add(tile);
        }
    }*/

    public void onSearchTypeChoiceBoxAction(ActionEvent actionEvent) {
        currentSearchType = searchTypeChoiceBox.getSelectionModel().getSelectedItem();
        searchField.setPromptText(currentSearchType.getPrompt());
    }
}
