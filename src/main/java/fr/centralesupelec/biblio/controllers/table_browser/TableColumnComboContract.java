package fr.centralesupelec.biblio.controllers.table_browser;

public interface TableColumnComboContract<T extends ComboBoxSelectable> extends TableColumnContract<T> {
    T[] getValues();
}
