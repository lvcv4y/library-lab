package fr.centralesupelec.biblio.controllers.searchers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.controllers.EditionViewController;
import fr.centralesupelec.biblio.controllers.homes.parentController;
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
    private final parentController mainController;
    private final static DatabaseAPI db = DatabaseAPI.getInstance();  // Static because it's a singleton

    public SearchEditionController(parentController parentController) {
        super("book-tile.fxml"); // TODO default values? newest books?
        this.mainController = parentController;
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
    }

    public void onSearchTypeChoiceBoxAction(ActionEvent actionEvent) {
        currentSearchType = searchTypeChoiceBox.getSelectionModel().getSelectedItem();
        searchField.setPromptText(currentSearchType.getPrompt());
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

    @Override
    protected Node getNodeFromObject(Edition o){
        Node n = super.getNodeFromObject(o);
        n.setOnMouseClicked(event -> {
            if(event.getClickCount() < 2) return;

            Node tabContent;
            FXMLLoader contentLoader =  new FXMLLoader(LibraryApplication.class.getResource("edition-view.fxml"));
            contentLoader.setController(new EditionViewController(o));

            try {
                tabContent = contentLoader.load();
                mainController.addSimpleTab("Détails - " + o.book().title(), false, tabContent);
            } catch (IOException e) {
                Logs.error(e);
                Popup.error("Impossible d'ouvrir la page d'information du livre : " + e.getMessage());
            }
        });
        return n;
    }
}
