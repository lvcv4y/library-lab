package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.controllers.AdminSanctionConfirmController;
import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.controllers.homes.HomeController;
import fr.centralesupelec.biblio.controllers.table_browser.abstractions.*;
import fr.centralesupelec.biblio.sql_dataclasses.AdminPermissions;
import fr.centralesupelec.biblio.sql_dataclasses.BorrowGroup;
import fr.centralesupelec.biblio.sql_dataclasses.User;
import fr.centralesupelec.biblio.sql_tables.DatabaseTables;
import fr.centralesupelec.biblio.sql_tables.SqlTable;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Logs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class UsersBrowserController extends TableBrowserController<User> {

    private record BorrowGroupWrapper(BorrowGroup group) implements ComboBoxSelectable {

        @Override
        public String getLabel() {
            return group.name();
        }

        @Override
        public Object getSqlValue() {
            return group.id();
        }

        // This may need to be changed if borrow group can be created dynamically, just like any enums.
        public final static BorrowGroupWrapper[] values;

        static {
            values = DatabaseAPI.getInstance().getRows(BorrowGroup.class).stream()
                    .map(BorrowGroupWrapper::new)
                    .toArray(BorrowGroupWrapper[]::new);
        }

        public static BorrowGroupWrapper valueOf(int groupId) {
            for (BorrowGroupWrapper wrapper : values) {
                if (wrapper.group.id() == groupId) {
                    return wrapper;
                }
            }

            return null;
        }
    }

    private final static TableColumnContract<User>[] columns = new TableColumnContract[]{
            new SimpleColumnContract<>(DatabaseTables.USERS.EMAIL, "Email", User::email),
            new SimpleColumnContract<>(DatabaseTables.USERS.FIRST_NAME, "FirstName", User::firstName),
            new SimpleColumnContract<>(DatabaseTables.USERS.LAST_NAME, "LastName", User::lastName),
            new SimpleEnumColumnContract<>(
                    DatabaseTables.USERS.PERMISSION,
                    "Permission",
                    User::permissions, null, true, null, AdminPermissions.values()
            ),
            // new SimpleColumnContract<User>(null, "Groupe d'emprunt", u -> u.borrowGroup().name())
            new SimpleEnumColumnContract<BorrowGroupWrapper, User>(
                    DatabaseTables.USERS.BORROW_GROUP,
                    "Groupe d'emprunt",
                    u -> BorrowGroupWrapper.valueOf(u.borrowGroup().id()),
                    null, true, null, BorrowGroupWrapper.values
            )
    };

    public UsersBrowserController(HomeController homeController){
    }

    @Override
    public TableColumnContract<User>[] getColumns() {
        return columns;
    }

    @Override
    public SqlTable linkedSqlTable() {
        return DatabaseTables.USERS;
    }

    @Override
    @FXML
    protected void initialize(){
        super.initialize();

        tableView.setOnMouseClicked(mouseEvent -> {
            if(mouseEvent.getButton() != MouseButton.SECONDARY) return;

            User target = tableView.getSelectionModel().getSelectedItem();
            if(target == null) return;

            try {
                FXMLLoader fxmlLoader = new FXMLLoader(LibraryApplication.class.getResource("admin-add-sanction.fxml"));
                fxmlLoader.setController(new AdminSanctionConfirmController(target));

                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.initStyle(StageStyle.UNDECORATED); // TODO Maybe change it when styling the app?
                stage.setTitle("Sanctionner");

                stage.setScene(new Scene(fxmlLoader.load()));
                stage.show();

            } catch(IOException e){
                Logs.error(e);
            }
        });
    }
}
