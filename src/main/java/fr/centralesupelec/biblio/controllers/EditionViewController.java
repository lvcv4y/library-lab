package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.sql_dataclasses.Contributor;
import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.sql_dataclasses.Writer;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.LocalCache;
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
    private final User currentUser;

    public static final DatabaseAPI db = DatabaseAPI.getInstance();

    public EditionViewController(Edition edition) {
        this.edition = edition;
        this.currentUser = LocalCache.currentUser;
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

        if(db.hasUserAlreadyAskedToBorrow(edition.isbn(), currentUser.id())){
            disableButtonOnLabel("Vous avez déjà demandé à emprunter ce livre.");
        } else if(!db.canUserBorrowAnotherBook(currentUser)){
            disableButtonOnLabel("Vous avez déjà réservé le maximum de livre que vous pouviez.");
        } else if(db.isUserBlackListed(currentUser.id())){
            disableButtonOnLabel("Vous avez été mis sur liste rouge.");
        }

        // The ImageView URL could be changed there, but that's not really a priority.
        // Also, boops boops is funny.
    }

    public void disableButtonOnLabel(String text){
        availabilityLabel.setText(text);
        borrowButton.setDisable(true);
    }

    public void onBorrowButtonAction(ActionEvent actionEvent) {
        db.makeBorrowRequest(edition.isbn(), currentUser.id());
        disableButtonOnLabel("Vous avez déjà demandé à emprunter ce livre.");
    }
}
