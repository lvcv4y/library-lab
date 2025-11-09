package fr.centralesupelec.biblio.controllers.table_browser;

public interface TableColumnComboContract<U extends ComboBoxSelectable, T> extends TableColumnContract<T> {
    U[] getValues();

    @Override
    U getLinkedProperty(T o);
}
