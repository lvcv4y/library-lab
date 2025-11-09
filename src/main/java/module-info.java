module fr.centralesupelec.biblio {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.ikonli.javafx;
    requires java.sql;
    requires java.sql.rowset;
    requires java.smartcardio;
    requires javafx.graphics;
    //requires eu.hansolo.tilesfx;

    opens fr.centralesupelec.biblio to javafx.fxml;
    exports fr.centralesupelec.biblio;
    exports fr.centralesupelec.biblio.sql_dataclasses;
    exports fr.centralesupelec.biblio.sql_tables;
    exports fr.centralesupelec.biblio.utils;
    opens fr.centralesupelec.biblio.utils to javafx.fxml;
    exports fr.centralesupelec.biblio.controllers;
    opens fr.centralesupelec.biblio.controllers to javafx.fxml;
}