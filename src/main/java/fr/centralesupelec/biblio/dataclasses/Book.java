package fr.centralesupelec.biblio.dataclasses;

import java.util.List;

public record Book(
        int id,
        String title,
        int firstReleaseYear,
        List<Writer> authors,
        List<String> keywords
) {
}
