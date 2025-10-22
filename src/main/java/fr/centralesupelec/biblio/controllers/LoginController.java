package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.DatabaseAPI;
import fr.centralesupelec.biblio.sql_dataclasses.User;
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
            // TODO Error message.
            return;
        }

        try {
            User u = DatabaseAPI.getInstance().getById(id, User.class);
            System.out.println(u);
        } catch (SQLException e) {
            // TODO Error message and shutdown the app.
            throw new RuntimeException(e);
        }
    }
}
