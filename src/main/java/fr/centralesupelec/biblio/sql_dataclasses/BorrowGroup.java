package fr.centralesupelec.biblio.sql_dataclasses;

public record BorrowGroup(
        int id,
        String name,
        int maxAmount,
        int maxDuration // in days
) {
}
