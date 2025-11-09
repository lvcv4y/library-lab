package fr.centralesupelec.biblio.controllers.table_browser.abstractions;

import java.util.List;
import java.util.function.Function;

public class SimpleEnumColumnContract<U extends ComboBoxSelectable, T>
        extends SimpleColumnContract<T>
        implements TableColumnComboContract<U, T>
{

    private final U[] values;

    public SimpleEnumColumnContract(
            String columnName,
            String label,
            Function<T, U> propertyFetcher,
            String promptText,
            boolean isSearchable,
            Function<String, List<T>> alternativeSearch,
            U[] values
    ) {
        super(columnName, label, propertyFetcher, promptText, ColumnType.ENUM, isSearchable, alternativeSearch);
        this.values = values;
    }

    @Override
    public U[] getValues() {
        return values;
    }

    // Warning is suppressed, as the constructor forces the return of propertyFetcher to be of type U
    @SuppressWarnings("unchecked")
    @Override
    public U getLinkedProperty(T o) {
        return (U) propertyFetcher.apply(o);
    }
}
