package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.Date;

public record BlacklistSanction(
        int id,
        Date start,
        Date end,
        String description,
        User user
) {

}
