package fr.centralesupelec.biblio;

import fr.centralesupelec.biblio.sql_dataclasses.BlacklistSanction;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Date;
import java.time.LocalDate;

public class AdminSanctionConfirmController {
    @FXML
    private Label titleLabel;

    @FXML
    private TextField descriptionField;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button cancelButton;

    @FXML
    private Button confirmButton;

    private final User target;
    public AdminSanctionConfirmController(User target) {
        this.target = target;
    }

    @FXML
    private void initialize() {
        titleLabel.setText(
                String.format(titleLabel.getText(), target.firstName() + " " + target.lastName())
        );

        startDatePicker.setValue(LocalDate.now());

        cancelButton.setOnAction(event -> ((Stage) cancelButton.getScene().getWindow()).close());

        confirmButton.setOnAction(event -> {
            /* value checks */
            if(startDatePicker.getValue() == null || endDatePicker.getValue() == null){
                Popup.error("Vous devez choisir une date de début et de sanction.");
                return;
            }

            if(startDatePicker.getValue().isAfter(endDatePicker.getValue())){
                Popup.error("La date de début est après celle de fin.");
                return;
            }

            if(descriptionField.getText().isEmpty()){
                Popup.error("Vous devez remplir une raison de la sanction.");
                return;
            }

            DatabaseAPI.getInstance().addSanction(
                    Date.valueOf(startDatePicker.getValue()),
                    Date.valueOf(endDatePicker.getValue()),
                    descriptionField.getText(),
                    target.id()
            );

            ((Stage) confirmButton.getScene().getWindow()).close();
        });
    }
}
