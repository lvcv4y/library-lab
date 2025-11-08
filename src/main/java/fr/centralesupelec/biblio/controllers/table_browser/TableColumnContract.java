package fr.centralesupelec.biblio.controllers.table_browser;

public interface TableColumnContract<T> {

    enum ColumnType {
        TEXT, DATE
    }

    String getColumnName();
    Object getLinkedProperty(T o);
    default ColumnType getType(){
        return ColumnType.TEXT;
    }

    default String getLabel(){
        return getColumnName();
    }

    default String getPromptText(){
        return "Rechercher par " + getLabel() + "...";
    }
}
