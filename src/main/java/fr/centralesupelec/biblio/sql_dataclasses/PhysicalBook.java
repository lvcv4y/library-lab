package fr.centralesupelec.biblio.sql_dataclasses;

public record PhysicalBook(
        int id,
        String condition,
        String additional_information,
        Edition edition
) {
}
