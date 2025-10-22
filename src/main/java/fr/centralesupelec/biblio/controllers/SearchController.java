package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.sql.SQLException;

public class SearchController {
    @FXML
    private TextField searchField;

    @FXML
    private ChoiceBox<String> searchTypeChoiceBox;

    @FXML
    private Button searchButton;

    @FXML
    private TilePane resultPane;

    @FXML
    private void initialize() throws IOException, SQLException {
        FXMLLoader fxmlLoader1 = new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
        fxmlLoader1.setController(new BookTileController(DatabaseAPI.getInstance().getById("9780553293357")));
        Parent root1 = fxmlLoader1.load();

        FXMLLoader fxmlLoader2 = new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
        Parent root2 = fxmlLoader2.load();

        FXMLLoader fxmlLoader3 = new FXMLLoader(LibraryApplication.class.getResource("book-tile.fxml"));
        Parent root3 = fxmlLoader3.load();
        resultPane.getChildren().addAll(root1, root2, root3);
    }
}
