package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.Date;

public record Writer(
        int id,
        String firstName,
        String lastName,
        Date birthDate
) {

}
