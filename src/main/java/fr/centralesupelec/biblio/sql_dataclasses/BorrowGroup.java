package fr.centralesupelec.biblio.sql_dataclasses;

public record BorrowGroup(
        Integer id,
        String name,
        int maxAmount,
        int maxDuration // in days
) implements Identifiable<Integer> {
}
