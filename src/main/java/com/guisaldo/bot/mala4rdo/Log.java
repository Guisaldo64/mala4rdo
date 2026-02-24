package com.guisaldo.bot.mala4rdo;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Sistema de registro de eventos en archivos de texto y consola
 */
public class Log {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String FILE_LOG = "bot_log.txt";
    private static final String FILE_SANCIONES = "sanciones.txt";
    
    // Colores ANSI para la terminal
    private static final String RESET = "\u001B[0m";
    private static final String BLACK = "\u001B[30m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";

    /**
     * Registra información general en el log
     */
    public static void info(String mensaje) {
        String linea = "[" + getFecha() + "] [INFO] " + mensaje;
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(CYAN + linea + RESET);
    }

    /**
     * Registra información de advertencia
     */
    public static void advertencia(String mensaje) {
        String linea = "[" + getFecha() + "] [ADVERTENCIA] " + mensaje;
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(YELLOW + linea + RESET);
    }

    /**
     * Registra errores
     */
    public static void error(String mensaje) {
        String linea = "[" + getFecha() + "] [ERROR] " + mensaje;
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(RED + linea + RESET);
    }

    /**
     * Registra éxitos
     */
    public static void exito(String mensaje) {
        String linea = "[" + getFecha() + "] [ÉXITO] " + mensaje;
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(GREEN + linea + RESET);
    }

    /**
     * Registra el uso de comandos y su latencia
     */
    public static void command(String usuario, String comando, long latencia) {
        String linea = String.format("[%s] [COMANDO] %s usó %s (%dms)", 
                getFecha(), usuario, comando, latencia);
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(MAGENTA + linea + RESET);
    }

    /**
     * Registra detalles de comandos
     */
    public static void comandoDetalle(String usuario, String comando, String accion, String detalles) {
        String linea = String.format("[%s] [COMANDO] Usuario: %s | Comando: %s | Acción: %s | Detalles: %s",
                getFecha(), usuario, comando, accion, detalles);
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(BLUE + linea + RESET);
    }

    /**
     * Registro detallado de sanciones para el archivo histórico
     */
    public static void registrarSancion(String tipo, String targetId, String targetName, String staffId, String staffName, String razon) {
        String linea = String.format("[%s] [%s] Objetivo: %s (%s) | Staff: %s (%s) | Razón: %s",
                getFecha(), tipo.toUpperCase(), targetName, targetId, staffName, staffId, razon);
        escribirArchivo(linea, FILE_SANCIONES);
        imprimirConsola(RED + linea + RESET);
    }

    /**
     * Registra detalles de exportación de configuración
     */
    public static void exportarConfig(String usuario, String estado) {
        String linea = String.format("[%s] [EXPORTAR] Usuario: %s | Estado: %s",
                getFecha(), usuario, estado);
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(GREEN + linea + RESET);
    }

    /**
     * Registra detalles de importación de configuración
     */
    public static void importarConfig(String usuario, String estado, String detalles) {
        String linea = String.format("[%s] [IMPORTAR] Usuario: %s | Estado: %s | Detalles: %s",
                getFecha(), usuario, estado, detalles);
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(GREEN + linea + RESET);
    }

    /**
     * Registra detalles de conexión a BD
     */
    public static void bdConexion(String estado, String detalles) {
        String linea = String.format("[%s] [BD] Estado: %s | Detalles: %s",
                getFecha(), estado, detalles);
        escribirArchivo(linea, FILE_LOG);
        if (estado.equalsIgnoreCase("Éxito")) {
            imprimirConsola(GREEN + linea + RESET);
        } else {
            imprimirConsola(RED + linea + RESET);
        }
    }

    /**
     * Registra detalles de permisos
     */
    public static void permisos(String usuario, String permiso, boolean tiene) {
        String estado = tiene ? "✅ SÍ" : "❌ NO";
        String linea = String.format("[%s] [PERMISOS] Usuario: %s | Permiso: %s | Tiene: %s",
                getFecha(), usuario, permiso, estado);
        escribirArchivo(linea, FILE_LOG);
        if (tiene) {
            imprimirConsola(GREEN + linea + RESET);
        } else {
            imprimirConsola(YELLOW + linea + RESET);
        }
    }

    /**
     * Registra detalles de DM
     */
    public static void dm(String usuario, String tipo, String estado) {
        String linea = String.format("[%s] [DM] Usuario: %s | Tipo: %s | Estado: %s",
                getFecha(), usuario, tipo, estado);
        escribirArchivo(linea, FILE_LOG);
        if (estado.contains("enviado")) {
            imprimirConsola(GREEN + linea + RESET);
        } else {
            imprimirConsola(RED + linea + RESET);
        }
    }

    /**
     * Registra detalles de eventos
     */
    public static void evento(String tipo, String descripcion) {
        String linea = String.format("[%s] [EVENTO] Tipo: %s | Descripción: %s",
                getFecha(), tipo, descripcion);
        escribirArchivo(linea, FILE_LOG);
        imprimirConsola(BLUE + linea + RESET);
    }

    /**
     * Obtiene la fecha y hora actual formateada
     */
    private static String getFecha() {
        return LocalDateTime.now().format(formatter);
    }

    /**
     * Escribe en archivo de log
     */
    private static void escribirArchivo(String linea, String archivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo, true))) {
            writer.write(linea);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error escribiendo log: " + e.getMessage());
        }
    }

    /**
     * Imprime en consola con color
     */
    private static void imprimirConsola(String mensaje) {
        System.out.println(mensaje);
    }
}