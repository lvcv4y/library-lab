package fr.centralesupelec.biblio.sql_dataclasses;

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
