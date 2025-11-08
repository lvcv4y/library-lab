package fr.centralesupelec.biblio.controllers.table_browser;

public interface TableColumnContract<T> {
    String getColumnName();
    String getLinkedProperty(T o);

    default String getLabel(){
        return getColumnName();
    }

    default String getPromptText(){
        return "Rechercher par " + getLabel() + "...";
    }

    /*static TableColumnContract simpleColumn(String columnName, String property) {
        return new TableColumnContract() {
            @Override
            public String getColumnName() {
                return columnName;
            }

            @Override
            public String getLinkedProperty() {
                return property;
            }
        };
    }*/
}
