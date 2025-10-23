package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.sql_dataclasses.Contributor;
import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.sql_dataclasses.Writer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import java.util.stream.Collectors;

public class EditionViewController {
    @FXML
    private ImageView imageView;
    
    @FXML
    private Label titleLabel;

    @FXML
    private Label authorLabel;

    @FXML
    private Label editorLabel;

    @FXML
    private Label isbnLabel;

    @FXML
    private Label releaseYearLabel;

    @FXML
    private Label contributorsLabel;

    @FXML
    private Label availabilityLabel;

    @FXML
    private Button borrowButton;

    private final Edition edition;

    public EditionViewController(Edition edition) {
        this.edition = edition;
    }

    @FXML
    private void initialize() {
        titleLabel.setText(edition.book().title());
        authorLabel.setText(
                edition.book().authors().stream()
                        .map(Writer::prettyName)
                        .collect(Collectors.joining(", "))
        );

        isbnLabel.setText("ISBN : " + edition.isbn());
        releaseYearLabel.setText("Publié en : " + edition.releaseYear());
        editorLabel.setText("Éditeur : " + edition.editor());
        contributorsLabel.setText(
                edition.contributors().stream()
                        .map(Contributor::prettyName)
                        .collect(Collectors.joining(", "))
        );

        // The ImageView URL could be changed there, but that's not really a priority.
        // Also, boops boops is funny.
    }

    public void onBorrowButtonAction(ActionEvent actionEvent) {
        // That's a secret tool that will be useful later
    }
}
