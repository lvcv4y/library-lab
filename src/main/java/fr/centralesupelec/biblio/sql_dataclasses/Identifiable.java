package fr.centralesupelec.biblio.sql_dataclasses;

public interface Identifiable<T> {
    default T getId(){
        return id();
    };

    T id();
}
