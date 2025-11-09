package fr.centralesupelec.biblio;

import fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest;
import fr.centralesupelec.biblio.sql_dataclasses.PhysicalBook;
import fr.centralesupelec.biblio.sql_dataclasses.Writer;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Logs;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;

import java.sql.Date;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

public class AdminBorrowRequestTileController {
    private static final DatabaseAPI db = DatabaseAPI.getInstance();

    @FXML
    private Label askerLabel;

    @FXML
    private ComboBox<PhysicalBook> physicalBookPicker;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Label titleLabel;

    @FXML
    private Label authorLabel;

    @FXML
    private ImageView imageView;

    @FXML
    private Label isbnLabel;

    @FXML
    private Button acceptButton;

    @FXML
    private Button cancelButton;

    private final BorrowRequest request;

    public AdminBorrowRequestTileController(BorrowRequest request){
        this.request = request;
    }

    @FXML
    private void initialize(){
        titleLabel.setText(request.edition().book().title());
        isbnLabel.setText(request.edition().isbn());

        authorLabel.setText(
                request.edition().book().authors().stream()
                        .map(Writer::prettyName)
                        .collect(Collectors.joining(", "))
        );

        physicalBookPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(PhysicalBook physicalBook) {
                if(physicalBook == null) return "";
                return physicalBook.id().toString();
            }

            @Override
            public PhysicalBook fromString(String s) {
                Logs.error("StringConvert.fromString got called to retrieve PhysicalBook");
                return null;
            }
        });

        // The ImageView URL could be changed there, but that's not really a priority.
        // Also, boops boops is funny.

        askerLabel.setText(
                "Demandé par " + request.user().firstName() + " " + request.user().lastName()
        );


        startDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            if(oldValue != null || newValue == null) return;

            endDatePicker.setValue(newValue.plusDays(request.user().borrowGroup().maxDuration()));
            updateAvailablePhysicalBook();
        });

        // TODO Fill combobox

        cancelButton.setOnAction(e ->
            db.updateSingleColumn(request, DatabaseTables.BORROW_REQUEST.STATUS, BorrowRequest.StatusValues.REFUSED.toString())
        );

        acceptButton.setOnAction(e -> {

            /* value checks */
            if(startDatePicker.getValue() == null || endDatePicker.getValue() == null){
                Popup.error("Vous devez choisir une date de début et de fin d'emprunt.");
                return;
            }

            if(startDatePicker.getValue().isAfter(endDatePicker.getValue())){
                Popup.error("La date de début est après celle de fin.");
                return;
            }

            PhysicalBook book = physicalBookPicker.getValue();

            if(
                    ChronoUnit.DAYS.between(startDatePicker.getValue(), endDatePicker.getValue()) > request.user().borrowGroup().maxAmount()
            ){
                Popup.error("L'utilisateur n'a pas le droit de faire un emprunt aussi long.");
                return;
            }

            if(book == null){
                Popup.error("Veuillez sélectionner quel livre physique vous souhaitez prêter à l'utilisateur");
                return;
            }

            /* More subtle ones, mainly because the front end is not responsive :( */
            if(!db.canUserBorrowAnotherBook(request.user())){
                Popup.error("L'utilisateur a déjà emprunté le maximum de livre qu'il pouvait.");
                return;
            }

            if(db.isUserBlackListed(request.user().id())){
                Popup.error("L'utilisateur a été blacklisté.");
                return;
            }

            // Might be weird, but prevent "race" condition (somehow the chosen physical book was already picked).
            updateAvailablePhysicalBook();
            if(!physicalBookPicker.getItems().contains(book)) {
                Popup.error("Le livre physique choisit n'est plus disponible");
                return;
            }

            db.acceptBorrowRequest(
                    Date.valueOf(startDatePicker.getValue()),
                    Date.valueOf(endDatePicker.getValue()),
                    book.id(),
                    request.user().id()
            );

            acceptButton.setDisable(true);
            cancelButton.setDisable(true);
            db.updateSingleColumn(request, DatabaseTables.BORROW_REQUEST.STATUS, BorrowRequest.StatusValues.APPROVED.toString());
        });
    }

    public void updateAvailablePhysicalBook(){
        physicalBookPicker.getItems().clear();
        physicalBookPicker.getItems().addAll(
                db.getPhysicalBooksAvailableBetween(
                        request.edition().isbn(),
                        Date.valueOf(startDatePicker.getValue()),
                        Date.valueOf((endDatePicker.getValue()))
                )
        );
    }
}
