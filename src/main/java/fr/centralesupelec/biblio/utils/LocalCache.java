package fr.centralesupelec.biblio.utils;

import fr.centralesupelec.biblio.sql_dataclasses.User;

/*
 * This class will be used to centralize some data, so that they are not forgotten when the user moves across views.
 * We could've passed them separately in the Controller's constructor, but that would make everything heavier
 * (Java is verbose enough innit?).
 *
 * For now, everything will be public (nothing to prevent race conditions, so the code better be thread safe)
 * and static (only one LocalCache).
 * Both of these assumptions could be qualified, and code changes could be needed (implementation of setters with Lock,
 * or non-static attributes, and a LocalCache being passed as an argument
 * to each Controller constructor (maybe superclass?)).
 */
public class LocalCache {

    // Yes, we are storing a whole user, and we will use its id to check its permissions etc.
    // Yes, it is unsecure, but hey, we are directly plugged to the database, aren't we?
    // In real life scenario, we would have a signed JWT and a backend check on every endpoint.
    public static User currentUser;

    // One might prefer a non-singleton DatabaseAPI. This is where I would've put it.
    // public static DatabaseAPI db;

    // If statically initialized, make it final and create it here.
    /*
    static {
        db = new DatabaseAPI("bla bla");
    }
    */
}
