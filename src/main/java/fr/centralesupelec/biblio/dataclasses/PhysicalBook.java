package fr.centralesupelec.biblio.dataclasses;

public record PhysicalBook(
        int id,
        String isbn,
        String condition,
        String additional_information
) {
}
