package com.guisaldo.bot.mala4rdo;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Sistema de registro de eventos en archivos de texto.
 * Event logging system for text files.
 */
public class Log {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String FILE_LOG = "bot_log.txt";
    private static final String FILE_SANCIONES = "sanciones.txt";

    /**
     * Registra información general en el log.
     * Logs general information.
     */
    public static void info(String mensaje) {
        String linea = "[" + getFecha() + "] [INFO] " + mensaje;
        escribir(linea, FILE_LOG);
    }

    /**
     * Registra el uso de comandos y su latencia.
     * Logs command usage and response latency.
     */
    public static void command(String usuario, String comando, long latencia) {
        String linea = String.format("[%s] [COMANDO] %s usó %s (%dms)", 
                getFecha(), usuario, comando, latencia);
        escribir(linea, FILE_LOG);
    }

    /**
     * Registro detallado de sanciones para el archivo histórico.
     * Detailed sanction records for the history file.
     */
    public static void registrarSancion(String tipo, String targetId, String targetName, String staffId, String staffName, String razon) {
        String linea = String.format("[%s] [%s] Target: %s (%s) | Staff: %s (%s) | Razón: %s",
                getFecha(), tipo.toUpperCase(), targetName, targetId, staffName, staffId, razon);
        escribir(linea, FILE_SANCIONES);
    }

    /**
     * Obtiene la fecha y hora actual formateada.
     * Gets the current formatted date and time.
     */
    private static String getFecha() {
        return LocalDateTime.now().format(formatter);
    }

    /**
     * Método centralizado para la escritura de archivos.
     * Centralized method for file writing.
     */
    private static void escribir(String linea, String archivo) {
        // Mostrar en consola / Display in console
        System.out.println(linea); 
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo, true))) {
            writer.write(linea);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error escribiendo log / Error writing log: " + e.getMessage());
        }
    }
}