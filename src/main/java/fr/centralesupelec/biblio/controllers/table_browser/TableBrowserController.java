package fr.centralesupelec.biblio.controllers.table_browser;

import fr.centralesupelec.biblio.sql_dataclasses.Identifiable;
import fr.centralesupelec.biblio.sql_tables.SqlTable;
import fr.centralesupelec.biblio.utils.DatabaseAPI;
import fr.centralesupelec.biblio.utils.Logs;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

// TODO make ChoiceBox for enums
public abstract class TableBrowserController<T> {

    /**
     * Date Editing Cell, took and adapted from: <a href="https://gist.github.com/haisi/0a82e17daf586c9bab52">gitHub</a>
     */
    class DateEditingCell extends TableCell<T, Date> {

        private DatePicker datePicker;

        private DateEditingCell() {
        }

        @Override
        public void startEdit() {
            if (!isEmpty()) {
                super.startEdit();
                createDatePicker();
                setText(null);
                setGraphic(datePicker);
            }
        }

        @Override
        public void cancelEdit() {
            super.cancelEdit();

            setText(getDate().toString());
            setGraphic(null);
        }

        @Override
        public void updateItem(Date item, boolean empty) {
            super.updateItem(item, empty);

            if (empty) {
                setText(null);
                setGraphic(null);
            } else {
                if (isEditing()) {
                    if (datePicker != null) {
                        datePicker.setValue(getDate());
                    }
                    setText(null);
                    setGraphic(datePicker);
                } else {
                    setText(getDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)));
                    setGraphic(null);
                }
            }
        }

        private void createDatePicker() {

            datePicker = new DatePicker(getItem().toLocalDate());
            datePicker.setMinWidth(this.getWidth() - this.getGraphicTextGap() * 2);
            datePicker.setOnAction((e) -> {
                System.out.println("Committed: " + datePicker.getValue().toString());
                commitEdit(Date.valueOf(datePicker.getValue()));
            });
        }

        private LocalDate getDate() {
            return getItem() == null ? LocalDate.now() : getItem().toLocalDate();
        }
    }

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

            TableColumn<T, ?> genCol;

            // Make column editable only if what is shown has a real meaning for the given table.
            if(colContract.getColumnName() != null){
                if(colContract.getType() == TableColumnContract.ColumnType.DATE) {
                    TableColumn<T, Date> col = new TableColumn<>(colContract.getLabel());
                    col.setCellFactory((TableColumn<T, Date> param) -> new DateEditingCell());
                    col.setCellValueFactory(p ->
                            new SimpleObjectProperty<>((Date) colContract.getLinkedProperty(p.getValue()))
                    );

                    genCol = col;
                } else { // Defaults to classical TEXT

                    TableColumn<T, String> col = new TableColumn<>(colContract.getLabel());
                    col.setCellFactory(TextFieldTableCell.forTableColumn());
                    col.setCellValueFactory(
                            p ->
                                    new SimpleStringProperty(
                                            colContract.getLinkedProperty(p.getValue()) == null
                                                    ? ""
                                                    : colContract.getLinkedProperty(p.getValue()).toString()
                                    )
                    );

                    genCol = col;
                }
            } else {
                TableColumn<T, String> col = new TableColumn<>(colContract.getLabel());
                col.setCellValueFactory(
                        p ->
                                new SimpleStringProperty(colContract.getLinkedProperty(p.getValue()).toString())
                );
                genCol = col;
            }


            genCol.setOnEditCommit(event -> {
                Object newValue = event.getNewValue();
                Object oldValue = event.getOldValue();
                if(newValue == null) return;

                if(newValue instanceof String && oldValue instanceof String){
                    if(((String) newValue).isEmpty() && ((String) oldValue).isEmpty()) return;
                }

                T o = event.getRowValue();
                TableColumnContract<T> column = getColumns()[event.getTablePosition().getColumn()];

                if(!(o instanceof Identifiable<?>)) return;
                Logs.info("Updating Row \"" + o + "\" with value \"" + newValue + "\" for column " + column.getColumnName());
                db.updateSingleColumn((Identifiable<?>) o, column.getColumnName(), newValue);
            });

            tableView.getColumns().add(genCol);

            if(colContract.isSearchable())
                searchMethodChoiceBox.getItems().add(new LabeledColumnContact(colContract));
        }

        searchMethodChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            searchField.setPromptText(newValue.getInnerContract().getPromptText());
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue == null || newValue.isEmpty()) return;
            TableColumnContract<T> column = searchMethodChoiceBox.getSelectionModel().getSelectedItem().getInnerContract();
            if(column.isSearchable()) {
                tableView.getItems().clear();
                tableView.getItems().addAll(column.search((Class<T>) linkedSqlTable().getLinkedClass(), newValue));
            }
        });

        tableView.setEditable(true);
        tableView.getSelectionModel().cellSelectionEnabledProperty().set(true);

        tableView.getItems().addAll((List<T>) db.getRows(linkedSqlTable().getLinkedClass()));
        searchMethodChoiceBox.getSelectionModel().select(0);
    }


    public abstract TableColumnContract<T>[] getColumns();
    public abstract SqlTable linkedSqlTable();
}
