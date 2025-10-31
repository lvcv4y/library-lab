package fr.centralesupelec.biblio.controllers.edition_tiles;

import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.sql_dataclasses.Writer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import java.util.stream.Collectors;

/**
 * This abstract class factorize the code of tiles that represents an Edition object, or
 * display information on a given Edition (passed in the constructor).
 */
public abstract class EditionTileController {
    @FXML
    protected Label titleLabel;

    @FXML
    protected Label authorLabel;

    @FXML
    protected ImageView imageView;

    @FXML
    protected Label isbnLabel;

    protected final Edition edition;

    protected EditionTileController(Edition edition) {
        this.edition = edition;
    }

    @FXML
    protected void initialize() {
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
