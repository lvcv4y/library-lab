package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.Date;

public record Writer(
        Integer id,
        String firstName,
        String lastName,
        Date birthDate
) implements Identifiable<Integer> {

    public String prettyName() {
        return firstName + " " + lastName.toUpperCase();
    }
}
