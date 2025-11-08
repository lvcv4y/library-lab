package fr.centralesupelec.biblio.sql_dataclasses;

public record PhysicalBook(
        Integer id,
        String condition,
        String additional_information,
        Edition edition
) implements Identifiable<Integer> {
}
