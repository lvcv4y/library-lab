package fr.centralesupelec.biblio;

import fr.centralesupelec.biblio.sql_dataclasses.User;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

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
    }
}
