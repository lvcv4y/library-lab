package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class AdminBorrowRequestManagementController {
    private static final DatabaseAPI db = DatabaseAPI.getInstance();

    @FXML
    private VBox tileVBox;

    @FXML
    private void initialize(){
        for(BorrowRequest br : db.getPendingBorrowRequests()){
            try {
                FXMLLoader contentLoader =  new FXMLLoader(LibraryApplication.class.getResource("admin-borrow-request-tile.fxml"));
                contentLoader.setController(new AdminBorrowRequestTileController(br));
                tileVBox.getChildren().add(contentLoader.load());
            } catch (IOException e) {
                Popup.error(e.getMessage());
            }
        }
    }
}
