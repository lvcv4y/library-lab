package fr.centralesupelec.biblio.utils;

/*
 * This class centralizes the logging methods.
 * For now, nothing fancy: it just prints everything in the console.
 * However, one might want log files, remote sending,...
 *
 * All methods here are static.
 */
public class Logs {

    // Error
    public static void error(Exception e){
        Logs.error(e + " " + e.getMessage());
        e.printStackTrace();
    }

    public static void error(String error){
        System.out.println("[!!] Error: " + error);
    }

    // "Neutral" logs
    public static void info(String info){
        System.out.println("[*] " + info);
    }
}
