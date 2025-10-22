package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.sql_dataclasses.Writer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import java.util.stream.Collectors;

public class BookTileController {
    @FXML
    private Label titleLabel;

    @FXML
    private Label authorLabel;

    @FXML
    private ImageView imageView;

    @FXML
    private Label isbnLabel;

    private final Edition edition;

    public BookTileController(Edition edition) {
        this.edition = edition;
    }

    @FXML
    private void initialize() {
        titleLabel.setText(edition.book().title());
        isbnLabel.setText(edition.isbn());

        authorLabel.setText(
                edition.book().authors().stream()
                        .map(Writer::prettyName)
                        .collect(Collectors.joining(", "))
        );

        // The ImageView URL could be changed there, but that's not really a priority.
        // Also, boops boops is funny.
    }
}
