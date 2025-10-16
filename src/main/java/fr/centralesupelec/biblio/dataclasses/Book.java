package fr.centralesupelec.biblio.dataclasses;

import java.util.List;

public record Book(
        int id,
        String title,
        int firstYearRelease,
        List<Writer> authors,
        List<String> keywords
) {
}
