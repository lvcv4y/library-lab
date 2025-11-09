package fr.centralesupelec.biblio.controllers.table_browser.abstractions;

public interface TableColumnComboContract<U extends ComboBoxSelectable, T> extends TableColumnContract<T> {
    U[] getValues();

    @Override
    U getLinkedProperty(T o);
}
