package fr.centralesupelec.biblio.dataclasses;

public record BorrowGroup(
        int id,
        String name,
        int maxAmount,
        int maxDuration // in days
) {
}
