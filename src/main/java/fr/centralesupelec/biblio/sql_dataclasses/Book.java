package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.List;

public record Book(
        Integer id,
        String title,
        int firstReleaseYear,
        List<Writer> authors,
        List<String> keywords
) implements Identifiable<Integer> {
}
