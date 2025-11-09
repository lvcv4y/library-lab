package fr.centralesupelec.biblio.controllers.table_browser.abstractions;

import fr.centralesupelec.biblio.utils.DatabaseAPI;

import java.util.List;

public interface TableColumnContract<T> {

    DatabaseAPI db = DatabaseAPI.getInstance();

    enum ColumnType {
        TEXT, DATE, ENUM
    }

    String getColumnName();
    Object getLinkedProperty(T o);
    default ColumnType getType(){
        return ColumnType.TEXT;
    }

    boolean isSearchable();

    default List<T> search(Class<T> clazz, String search) {
        return db.searchByColumn(clazz, getColumnName(), search);
    }

    default String getLabel(){
        return getColumnName();
    }

    default String getPromptText(){
        return "Rechercher par " + getLabel() + "...";
    }
}
