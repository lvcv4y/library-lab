package fr.centralesupelec.biblio;

import javafx.application.Application;

import java.sql.*;

public class Launcher {
    public static void main(String[] args) throws Exception {

        DatabaseAPI db =  DatabaseAPI.getInstance();
        Statement stmt = db.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM book");
        ResultSetMetaData rsmd = rs.getMetaData();
        int columnsNumber = rsmd.getColumnCount();

        for (int i = 1; i <= columnsNumber; i++) {
            if (i > 1) System.out.print(", ");
            System.out.print(rsmd.getColumnName(i));
        }
        System.out.println();

        while(rs.next()) {

            for (int i = 1; i <= columnsNumber; i++) {
                if (i > 1) System.out.print(", ");
                System.out.print(rs.getString(i));
            }
            System.out.println();
        }

        // Application.launch(HelloApplication.class, args);
        db.close();
    }
}
