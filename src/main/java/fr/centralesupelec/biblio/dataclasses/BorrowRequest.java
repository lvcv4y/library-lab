package fr.centralesupelec.biblio.dataclasses;

import java.util.Date;

public record BorrowRequest(
        int id,
        Date sentDate,
        String status,
        Edition edition,
        User user
) {
}
