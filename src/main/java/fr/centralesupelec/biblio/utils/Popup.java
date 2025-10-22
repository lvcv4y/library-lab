package fr.centralesupelec.biblio.utils;

import javafx.scene.control.Alert;

/*
 * Here are static methods to spawn Popups (= little windows that shows a message to the user).
 * It allows consistency across the whole apps, avoid code repetition and make style changes easier.
 *
 * By default, all alert are "showAndWait"-ed: the code resumes on pop-up close.
 * For now, the methods does not return anything. It might need a change in the future.
 */
public class Popup {
    // Error popup
    public static void error(String content){ Popup.error(null, null, content); }
    public static void error(String header, String content){ Popup.error(null, header, content); }
    public static void error(String title, String header, String content) {
        if (title == null) title = "Oops! An error occurred";
        if (header == null) header = "Error";

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        alert.showAndWait();
    }
}
