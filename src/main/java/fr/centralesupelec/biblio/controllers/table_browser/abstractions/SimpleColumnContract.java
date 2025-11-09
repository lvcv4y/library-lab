package fr.centralesupelec.biblio.controllers.table_browser.abstractions;

import java.util.List;
import java.util.function.Function;

/**
 * Enums do not allow inheritance, so we are limited to interfaces, which can lead to quite
 * repetitive code. This class gives a simple implementation of the TableColumnContract, to reduce boilerplate code
 * for simple cases.
 * @param <T> Row type.
 */
public class SimpleColumnContract<T> implements TableColumnContract<T> {

    protected final String columnName;
    protected final Function<T, ?> propertyFetcher;
    protected final String label;
    protected final ColumnType type;
    protected final boolean isSearchable;
    protected final Function<String, List<T>> alternativeSearch;
    protected final String promptText;

    // By default, disable search for weird types.
    public SimpleColumnContract(String columnName, String label, Function<T, ?> propertyFetcher, ColumnType type) {
        this(columnName, label, propertyFetcher, null, type, (type == ColumnType.TEXT), null);
    }

    public SimpleColumnContract(String columnName, String label, Function<T, String> propertyFetcher, Function<String, List<T>> alternativeSearch) {
        this(columnName, label, propertyFetcher, null, ColumnType.TEXT, true, alternativeSearch);
    }

    public SimpleColumnContract(String columnName, String label, Function<T, String> propertyFetcher, boolean isSearchable) {
        this(columnName, label, propertyFetcher, null, ColumnType.TEXT, isSearchable, null);
    }

    public SimpleColumnContract(String columnName, String label, Function<T, String> propertyFetcher) {
        this(columnName, label, propertyFetcher, null, ColumnType.TEXT, true, null);
    }

    // Everything but prompt text
    public SimpleColumnContract(
            String columnName,
            String label,
            Function<T, ?> propertyFetcher,
            ColumnType type,
            boolean isSearchable,
            Function<String, List<T>> alternativeSearch
    ){
        this(columnName, label, propertyFetcher, null, type, isSearchable, alternativeSearch);
    }

    public SimpleColumnContract(
            String columnName,
            String label,
            Function<T, ?> propertyFetcher,
            String promptText,
            ColumnType type,
            boolean isSearchable,
            Function<String, List<T>> alternativeSearch
    ) {
        this.columnName = columnName;
        this.propertyFetcher = propertyFetcher;
        this.label = label;
        this.type = type;
        this.isSearchable = isSearchable;
        this.alternativeSearch = alternativeSearch;
        this.promptText = promptText;
    }


    @Override
    public String getColumnName() {
        return columnName;
    }

    @Override
    public Object getLinkedProperty(T o) {
        return propertyFetcher.apply(o);
    }

    @Override
    public ColumnType getType() {
        return type;
    }

    @Override
    public boolean isSearchable() {
        return isSearchable;
    }

    @Override
    public List<T> search(Class<T> clazz, String search) {
        if(alternativeSearch == null)
            return TableColumnContract.super.search(clazz, search);

        return alternativeSearch.apply(search);
    }

    @Override
    public String getLabel() {
        if(label == null)
            return TableColumnContract.super.getLabel();

        return label;
    }

    @Override
    public String getPromptText() {
        if(promptText == null)
            return TableColumnContract.super.getPromptText();

        return promptText;
    }
}
