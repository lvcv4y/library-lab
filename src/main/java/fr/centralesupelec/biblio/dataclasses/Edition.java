package fr.centralesupelec.biblio.dataclasses;

import java.util.List;

public record Edition(
        String isbn,
        Book book,
        int releaseYear,
        List<Contributor> contributors
) {
}
