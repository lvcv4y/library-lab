package fr.centralesupelec.biblio.controllers;

import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.utils.LocalCache;
import fr.centralesupelec.biblio.utils.Logs;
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
        User u;

        try{
            id = Integer.parseInt(user);
        } catch(NumberFormatException e){
            Logs.error("Wrong id format");
            Popup.error("Wrong id format");
            return;
        }

        try {
            u = DatabaseAPI.getInstance().login(id);
        } catch (SQLException e) {
            Logs.error(e);
            Popup.error("A fatal SQL error occurred. You forgot to start-up dat MariaDB server didn't you >:(");
            return;
            // No need for shutdown, maybe it will work next time...
        }

        // Will have meaning later
        if(u == null){
            Popup.error("Wrong credentials");
            return;
        }

        LocalCache.currentUser = u;
        Logs.info(String.valueOf(u));

        // TODO close the login page and start the main page.
    }
}
