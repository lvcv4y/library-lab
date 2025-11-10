package fr.centralesupelec.biblio.controllers.edition_tiles;

import fr.centralesupelec.biblio.sql_dataclasses.BorrowEntry;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class BorrowEntryTileController extends EditionTileController {

    @FXML
    private Label dueLabel;

    private final BorrowEntry entry;

    public BorrowEntryTileController(BorrowEntry entry){
        super(entry.borrowedBook().edition());
        this.entry = entry;
    }

    @Override
    @FXML
    protected void initialize() {
        super.initialize();
        dueLabel.setText(entry.dueTo().toString());
    }
}
