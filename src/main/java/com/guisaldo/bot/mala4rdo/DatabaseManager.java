package com.guisaldo.bot.mala4rdo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Gestor de la base de datos MariaDB alojada en el Jail de FreeBSD.
 * Manager for the MariaDB database hosted in the FreeBSD Jail.
 */
public class DatabaseManager {
    private static String url;
    private static String user;
    private static String pass;
    private static String dbName;

    // Bloque estático para cargar la configuración al iniciar la clase
    // Static block to load configuration when the class is initialized
    static {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            prop.load(fis);
            url = prop.getProperty("DB_URL");
            user = prop.getProperty("DB_USER");
            pass = prop.getProperty("DB_PASS");
            dbName = prop.getProperty("DB_NAME");
        } catch (IOException e) {
            Log.info("Error cargando configuración de DB / Error loading DB config: " + e.getMessage());
        }
    }

    /**
     * Establece la conexión con la base de datos.
     * Establishes the database connection.
     */
    public static Connection getConnection() throws SQLException {
        // Combinamos la URL base con el nombre de la base de datos (bot_test o mala4rdo_db)
        // Combine the base URL with the database name (bot_test or mala4rdo_db)
        return DriverManager.getConnection(url + dbName, user, pass);
    }

    /**
     * Registra una sanción en la tabla de la base de datos.
     * Registers a sanction in the database table.
     */
    public static void registrarSancion(String tipo, String uId, String uTag, String modId, String razon) {
        String sql = "INSERT INTO sanciones (tipo, usuario_id, usuario_tag, moderador_id, razon) VALUES (?, ?, ?, ?, ?)";
        
        // Uso de try-with-resources para cerrar automáticamente la conexión
        // Use of try-with-resources to automatically close the connection
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tipo);    // BAN, MUTE, WARN...
            pstmt.setString(2, uId);     // User ID
            pstmt.setString(3, uTag);    // User Name/Tag
            pstmt.setString(4, modId);   // Staff ID
            pstmt.setString(5, razon);   // Reason
            
            pstmt.executeUpdate();
            Log.info("DB Update: " + tipo + " guardado para / saved for " + uTag);
            
        } catch (SQLException e) {
            Log.info("Error SQL en / SQL Error in " + dbName + ": " + e.getMessage());
        }
    }
}