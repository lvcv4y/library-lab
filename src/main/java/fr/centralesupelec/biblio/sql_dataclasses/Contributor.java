package fr.centralesupelec.biblio.sql_dataclasses;

public record Contributor(
        int id,
        String firstName,
        String lastName
) {

    public String prettyName() {
        return firstName + " " + lastName.toUpperCase();
    }
}
