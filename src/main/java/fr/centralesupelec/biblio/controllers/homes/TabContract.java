package fr.centralesupelec.biblio.controllers.homes;

/**
 * Represents what is needed for a given object to represent a "tab" as in HomeController.
 * This contract is defined as an interface to allow the use of enums
 * (there wouldn't be much code factorization with an abstract class anyway).
 */
public interface TabContract {

    String getViewPath();
    String getVisibleName();
    Class<?> getControllerClass();
    boolean canBeOpenedMultipleTimes();

    // I wish this worked :(
    /*
    default public String toString(){
        return getVisibleName();
    }
    */

    String toString();
}
