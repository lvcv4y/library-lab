package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController {
    @FXML
    private TextField userId;

    public void login(){

        // TODO Here will be implemented a "real" login process, but for now
        //  it just allows the end user to select any user in the database.

        String user = userId.getText();

        int id;

        try{
            id = Integer.parseInt(user);
        } catch(NumberFormatException e){
            System.out.println("Wrong id format");
            Popup.error("Wrong id format");
            return;
        }

        try {
            User u = DatabaseAPI.getInstance().getById(id, User.class);
            System.out.println(u);
        } catch (SQLException e) {
            Popup.error("A fatal SQL error occurred. You forgot to start-up dat MariaDB server didn't you >:(");
            // No need for shutdown, maybe it will work next time...
        }

        // TODO store current user, close the login page and start the main page.
    }
}
