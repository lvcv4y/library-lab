package fr.centralesupelec.biblio.dataclasses;

public record PhysicalBook(
        int id,
        String condition,
        String additional_information,
        Edition edition
) {
}
