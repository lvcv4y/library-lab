package fr.centralesupelec.biblio.dataclasses;

public record User (
        int id,
        String email,
        String firstName,
        String lastName,
        String hashedPassword,
        AdminPermissions permissions,
        BorrowGroup borrowGroup
){
}
