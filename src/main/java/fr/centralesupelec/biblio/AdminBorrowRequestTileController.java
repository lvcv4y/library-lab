package fr.centralesupelec.biblio;

import fr.centralesupelec.biblio.sql_dataclasses.BorrowRequest;
import fr.centralesupelec.biblio.sql_dataclasses.Writer;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import java.util.stream.Collectors;

public class AdminBorrowRequestTileController {
    @FXML
    private Label askerLabel;

    @FXML
    private ComboBox PhysicalBookPicker;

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

        // The ImageView URL could be changed there, but that's not really a priority.
        // Also, boops boops is funny.

        askerLabel.setText(
                "Demandé par " + request.user().firstName() + " " + request.user().lastName()
        );
    }
}
