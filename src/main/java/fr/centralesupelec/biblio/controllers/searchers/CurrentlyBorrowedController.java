package fr.centralesupelec.biblio.controllers.searchers;

import fr.centralesupelec.biblio.controllers.edition_tiles.BorrowEntryTileController;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowEntry;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.LocalCache;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

public class CurrentlyBorrowedController extends SearchController<BorrowEntry> {

    public static final String TILE_VIEW = "borrow-entry-tile.fxml";

    @FXML
    private VBox tileVBox;

    public CurrentlyBorrowedController() {
        super(TILE_VIEW, DatabaseAPI.getInstance().getCurrentlyBorrowedBy(LocalCache.currentUser.id()));
    }

    @Override
    protected ObservableList<Node> getObservableList() {
        return tileVBox.getChildren();
    }

    @Override
    protected Object getController(BorrowEntry o) {
        return new BorrowEntryTileController(o);
    }

    // TODO implement search?
    @Override
    protected List<BorrowEntry> search(String searchTerm) {
        return null;
    }

    @Override
    protected TextField getSearchTextField() {
        return null;
    }
}
