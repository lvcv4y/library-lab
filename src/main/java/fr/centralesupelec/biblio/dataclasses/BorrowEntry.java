package fr.centralesupelec.biblio.dataclasses;

import java.util.Date;

public record BorrowEntry(
    int id,
    Date startAt,
    Date dueTo,
    boolean retrieved,
    PhysicalBook borrowedBook,
    User borrower
){

}
