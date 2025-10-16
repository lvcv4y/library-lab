package fr.centralesupelec.biblio.dataclasses;

import java.util.Date;

public record BorrowRequest(
        int id,
        Date sentDate,
        User user,
        Edition edition
) {
}
