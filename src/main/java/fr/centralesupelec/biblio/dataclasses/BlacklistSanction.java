package fr.centralesupelec.biblio.dataclasses;

import java.util.Date;

public record BlacklistSanction(
        int id,
        Date start,
        Date end,
        User user,
        String description
) {

}
