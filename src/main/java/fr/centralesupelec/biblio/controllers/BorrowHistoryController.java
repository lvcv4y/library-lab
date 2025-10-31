package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.controllers.edition_tiles.BorrowTileController;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.LocalCache;
import fr.centralesupelec.biblio.utils.Logs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BorrowHistoryController {
    @FXML
    private VBox rowVBox;

    @FXML
    private void initialize(){

        User user = LocalCache.currentUser;
        DatabaseAPI db = DatabaseAPI.getInstance();
        List<Node> nodes = new ArrayList<>();

        for(BorrowRequest e : db.getBorrowRequestWithStatus(user.id(), BorrowRequest.StatusValues.RETRIEVED)){
            FXMLLoader loader = new FXMLLoader(LibraryApplication.class.getResource("borrow-tile.fxml"));
            loader.setController(new BorrowTileController(e.edition(), false));

            try {
                nodes.add(loader.load());
            } catch (IOException ex) {
                Logs.error(ex);
            }
        }

        rowVBox.getChildren().addAll(
                nodes
        );
    }
}
