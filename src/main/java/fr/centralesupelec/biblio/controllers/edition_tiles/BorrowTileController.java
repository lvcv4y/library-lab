package fr.centralesupelec.biblio.controllers.edition_tiles;

import fr.centralesupelec.biblio.sql_dataclasses.Edition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class BorrowTileController extends EditionTileController {

    @FXML
    private Button cancelButton;

    @FXML
    private VBox buttonVbox;

    private final boolean isCancellable;
    public BorrowTileController(Edition edition, boolean isCancellable) {
        super(edition);
        this.isCancellable = isCancellable;
    }

    @Override
    protected void initialize() {
        super.initialize();
        if(this.isCancellable){
            // TODO set actionButton
        } else {
            buttonVbox.setVisible(false);
            buttonVbox.setManaged(false);
        }
    }
}
