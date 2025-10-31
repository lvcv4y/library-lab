package fr.centralesupelec.biblio.controllers.searchers;

import fr.centralesupelec.biblio.controllers.edition_tiles.BorrowTileController;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest;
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

public class CurrentBorrowRequestController extends SearchController<Edition> {

    @FXML
    private VBox rowVBox;

    private static List<Edition> getDefaultValues(){
        User user = LocalCache.currentUser;
        DatabaseAPI db = DatabaseAPI.getInstance();
        return db.getBorrowRequestWithStatus(user.id(), BorrowRequest.StatusValues.PENDING)
                .stream()
                .map(BorrowRequest::edition)
                .toList();
    }

    public CurrentBorrowRequestController(){
        // Load default values
        super("borrow-tile.fxml", getDefaultValues());
    }

    @Override
    protected ObservableList<Node> getObservableList() {
        return this.rowVBox.getChildren();
    }

    @Override
    protected Object getController(Edition o) {
        return new BorrowTileController(o, true);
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
