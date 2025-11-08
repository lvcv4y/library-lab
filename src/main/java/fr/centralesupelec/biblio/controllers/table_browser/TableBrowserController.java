package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.sql_dataclasses.Identifiable;
import fr.centralesupelec.biblio.sql_tables.SqlTable;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Logs;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;

import java.util.List;

public abstract class TableBrowserController<T> {

    public static final DatabaseAPI db = DatabaseAPI.getInstance();

    private class LabeledColumnContact {
        private final TableColumnContract<T> innerContract;

        public LabeledColumnContact(TableColumnContract<T> innerContract) {
            this.innerContract = innerContract;
        }

        @Override
        public String toString(){
            return this.innerContract.getLabel();
        }

        public TableColumnContract<T> getInnerContract() {
            return this.innerContract;
        }
    }

    @FXML
    private TextField searchField;

    @FXML
    private ChoiceBox<LabeledColumnContact> searchMethodChoiceBox;

    @FXML
    private TableView<T> tableView;

    @SuppressWarnings("unchecked")
    @FXML
    protected void initialize() {
        for(TableColumnContract<T> colContract : getColumns()){
            TableColumn<T, String> col = new TableColumn<>(colContract.getLabel());
            col.setCellValueFactory(
                    p ->
                            new SimpleStringProperty(colContract.getLinkedProperty(p.getValue()))
            );

            col.setCellFactory(TextFieldTableCell.forTableColumn());

            col.setOnEditCommit(event -> {
                String s = event.getNewValue();
                if(s == null) return;

                T o = event.getRowValue();
                TableColumnContract<T> column = getColumns()[event.getTablePosition().getColumn()];

                if(!(o instanceof Identifiable<?>)) return;
                db.updateSingleColumn((Identifiable<?>) o, column.getColumnName(), s);

                System.out.println("New String:" + s);
                System.out.println("Row: " + o);
                System.out.println("column: " + column);
            });

            tableView.getColumns().add(col);
            searchMethodChoiceBox.getItems().add(new LabeledColumnContact(colContract));
        }

        searchMethodChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            searchField.setPromptText(newValue.getInnerContract().getPromptText());
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue == null || newValue.isEmpty()) return;

            String colName = searchMethodChoiceBox.getSelectionModel().getSelectedItem().getInnerContract().getColumnName();

            tableView.getItems().clear();
            tableView.getItems().addAll((List<T>) db.searchByColumn(linkedSqlTable().getLinkedClass(), colName, newValue));
        });

        tableView.setEditable(true);
        tableView.getSelectionModel().cellSelectionEnabledProperty().set(true);

        tableView.getItems().addAll((List<T>) db.getRows(linkedSqlTable().getLinkedClass()));
        searchMethodChoiceBox.getSelectionModel().select(0);
    }


    public abstract TableColumnContract<T>[] getColumns();
    public abstract SqlTable linkedSqlTable();
}
