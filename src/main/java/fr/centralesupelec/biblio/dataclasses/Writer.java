package fr.centralesupelec.biblio.dataclasses;

import java.util.Date;

public record Writer(
        int id,
        String firstName,
        String lastName,
        Date birthDate
) {

}
