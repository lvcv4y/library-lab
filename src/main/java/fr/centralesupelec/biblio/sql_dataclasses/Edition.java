package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.List;

public record Edition(
        String isbn,
        String editor,
        int releaseYear,
        Book book,
        List<Contributor> contributors
) implements Identifiable<String> {
    @Override
    public String id() {
        return isbn;
    }
}
