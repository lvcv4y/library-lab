package fr.centralesupelec.biblio.controllers.table_browser;

import java.util.List;
import java.util.function.Function;

public class SimpleEnumColumnContract<T extends ComboBoxSelectable>
        extends SimpleColumnContract<T>
        implements TableColumnComboContract<T>
{

    private final T[] values;

    public SimpleEnumColumnContract(
            String columnName,
            String label,
            Function<T, ?> propertyFetcher,
            String promptText,
            boolean isSearchable,
            Function<String, List<T>> alternativeSearch,
            T[] values
    ) {
        super(columnName, label, propertyFetcher, promptText, ColumnType.ENUM, isSearchable, alternativeSearch);
        this.values = values;
    }

    @Override
    public T[] getValues() {
        return values;
    }
}
