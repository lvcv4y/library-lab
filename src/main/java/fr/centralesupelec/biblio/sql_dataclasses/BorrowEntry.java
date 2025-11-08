package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.Date;

public record BorrowEntry(
    Integer id,
    Date startAt,
    Date dueTo,
    boolean retrieved,
    PhysicalBook borrowedBook,
    User borrower
) implements Identifiable<Integer> {
}
