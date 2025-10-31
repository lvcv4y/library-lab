package fr.centralesupelec.biblio.controllers.searchers;

import fr.centralesupelec.biblio.controllers.edition_tiles.BorrowTileController;
import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.LocalCache;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

public class BorrowHistoryController extends SearchController<Edition> {
    @FXML
    private VBox rowVBox;

    private static List<Edition> getDefaultValues(){
        User user = LocalCache.currentUser;
        DatabaseAPI db = DatabaseAPI.getInstance();
        return db.getBorrowFrom(user.id(), true)
                .stream()
                .map(be -> be.borrowedBook().edition())
                .toList();
    }


    public BorrowHistoryController(){
        // Load default values
        super("borrow-tile.fxml", getDefaultValues());
    }

    @Override
    protected ObservableList<Node> getObservableList() {
        return this.rowVBox.getChildren();
    }

    @Override
    protected Object getController(Edition o) {
        return new BorrowTileController(o, false);
    }


    // TODO implement search?
    @Override
    protected List<Edition> search(String searchTerm) {
        return null;
    }

    @Override
    protected TextField getSearchTextField() {
        return null;
    }
}
