package com.guisaldo.bot.mala4rdo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Gestor de la base de datos MariaDB
 * Ejecuta operaciones en un hilo separado para no bloquear el bot
 */
public class DatabaseManager {
    private static String url;
    private static String user;
    private static String pass;
    private static String dbName;

    static {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            prop.load(fis);
            url = prop.getProperty("DB_URL");
            user = prop.getProperty("DB_USER");
            pass = prop.getProperty("DB_PASS");
            dbName = prop.getProperty("DB_NAME");
            Log.bdConexion("Éxito", "Parámetros de BD cargados");
        } catch (IOException e) {
            Log.bdConexion("Error", "Error cargando configuración de BD: " + e.getMessage());
        }
    }

    /**
     * Establece la conexión con la base de datos
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url + dbName, user, pass);
    }

    /**
     * Registra una sanción en la tabla de la base de datos
     * Se ejecuta en un hilo separado para no bloquear el bot
     */
    public static void registrarSancion(String tipo, String uId, String uTag, String modId, String razon) {
        // Ejecutar en hilo de BD
        TaskManager.ejecutarTareaBD(() -> {
            String sql = "INSERT INTO sanciones (tipo, usuario_id, usuario_tag, moderador_id, razon) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, tipo);
                pstmt.setString(2, uId);
                pstmt.setString(3, uTag);
                pstmt.setString(4, modId);
                pstmt.setString(5, razon);
                
                pstmt.executeUpdate();
                SincronizadorBD.incrementarEnCola();
                Log.bdConexion("Éxito", tipo + " guardado para " + uTag);
                
            } catch (SQLException e) {
                Log.bdConexion("Error", "Error en " + dbName + ": " + e.getMessage());
            }
        });
    }

    /**
     * Obtiene información de la conexión
     */
    public static String obtenerEstadoBD() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                return "BD Conectada ✅";
            } else {
                return "BD Desconectada ❌";
            }
        } catch (SQLException e) {
            return "BD Error: " + e.getMessage();
        }
    }
}