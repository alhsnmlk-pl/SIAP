/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Al
 */
public final class DatabaseErrorLogger {

    private static final Logger LOGGER = Logger.getLogger(DatabaseErrorLogger.class.getName());

    private DatabaseErrorLogger() {
    }

    public static String pesanAman(Throwable error) {
        LOGGER.log(Level.SEVERE, "database operation failed", error);
        return "Silakan coba lagi.";
    }

    public static void catat(String operasi, Throwable error) {
        LOGGER.log(Level.SEVERE, operasi, error);
    }
}
