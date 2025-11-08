package fr.centralesupelec.biblio.sql_dataclasses;

public record Contributor(
        Integer id,
        String firstName,
        String lastName
) implements Identifiable<Integer> {

    public String prettyName() {
        return firstName + " " + lastName.toUpperCase();
    }
}
