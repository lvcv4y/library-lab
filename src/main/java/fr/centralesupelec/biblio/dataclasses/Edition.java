package fr.centralesupelec.biblio.dataclasses;

import java.util.List;

public record Edition(
        String isbn,
        String editor,
        int releaseYear,
        Book book,
        List<Contributor> contributors
) {
}
