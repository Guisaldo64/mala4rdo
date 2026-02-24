package com.guisaldo.bot.mala4rdo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;

/**
 * Sincronizador de base de datos
 * Se encarga de mantener sincronizadas las sanciones y realizar limpiezas periódicas
 */
public class SincronizadorBD {
    
    private static boolean sincronizandose = false;
    private static long ultimaSincronizacion = 0;
    private static int sancionesEnColaBD = 0;

    /**
     * Inicia el proceso de sincronización periódica
     * Se ejecuta cada 5 minutos
     */
    public static void iniciarSincronizacion() {
        Log.evento("SINCRONIZADOR BD", "Iniciando sincronizador de base de datos");
        
        // Sincronización cada 5 minutos
        TaskManager.ejecutarTarePeriodica(
            SincronizadorBD::sincronizar,
            5,      // delay inicial
            5,      // periodo
            TimeUnit.MINUTES
        );
        
        Log.exito("Sincronizador de BD iniciado - Interval: cada 5 minutos");
    }

    /**
     * Realiza la sincronización de la base de datos
     */
    private static void sincronizar() {
        if (sincronizandose) {
            Log.advertencia("Sincronización ya en progreso, saltando ciclo");
            return;
        }

        sincronizandose = true;
        long inicio = System.currentTimeMillis();
        
        try {
            Log.info("Iniciando ciclo de sincronización de BD");
            
            // Verificar conexión a BD
            verificarConexionBD();
            
            // Validar integridad de sanciones
            validarIntegridadSanciones();
            
            // Limpiar datos obsoletos (opcional)
            limpiarDatosObsoletos();
            
            ultimaSincronizacion = System.currentTimeMillis();
            long duracion = System.currentTimeMillis() - inicio;
            
            Log.exito("Sincronización completada en " + duracion + "ms");
            
        } catch (Exception e) {
            Log.error("Error durante sincronización: " + e.getMessage());
        } finally {
            sincronizandose = false;
        }
    }

    /**
     * Verifica la conexión a la base de datos
     */
    private static void verificarConexionBD() {
        try (Connection conn = DatabaseManager.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                Log.exito("Conexión a BD verificada - OK");
            } else {
                Log.error("Conexión a BD fallida");
            }
        } catch (SQLException e) {
            Log.error("Error verificando conexión a BD: " + e.getMessage());
        }
    }

    /**
     * Valida la integridad de las sanciones en la BD
     */
    private static void validarIntegridadSanciones() {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "SELECT COUNT(*) as total FROM sanciones";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    int totalSanciones = rs.getInt("total");
                    Log.info("Sanciones en BD: " + totalSanciones);
                }
            }
        } catch (SQLException e) {
            Log.error("Error validando integridad de sanciones: " + e.getMessage());
        }
    }

    /**
     * Limpia datos obsoletos de la base de datos
     * (Opcional: puedes eliminar sanciones más antiguas de X días)
     */
    private static void limpiarDatosObsoletos() {
        try (Connection conn = DatabaseManager.getConnection()) {
            // Ejemplo: Eliminar sanciones más antiguas de 90 días
            String sql = "DELETE FROM sanciones WHERE fecha < DATE_SUB(NOW(), INTERVAL 90 DAY)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                int filasEliminadas = pstmt.executeUpdate();
                if (filasEliminadas > 0) {
                    Log.info("Se eliminaron " + filasEliminadas + " sanciones obsoletas");
                }
            }
        } catch (SQLException e) {
            Log.error("Error limpiando datos obsoletos: " + e.getMessage());
        }
    }

    /**
     * Obtiene el estado de la sincronización
     */
    public static String obtenerEstado() {
        return String.format(
            "Sincronizándose: %s | Última: %d ms atrás | En cola: %d",
            sincronizandose ? "SÍ" : "NO",
            System.currentTimeMillis() - ultimaSincronizacion,
            sancionesEnColaBD
        );
    }

    /**
     * Incrementa el contador de sanciones en cola
     */
    public static void incrementarEnCola() {
        sancionesEnColaBD++;
    }

    /**
     * Decrementa el contador de sanciones en cola
     */
    public static void decrementarEnCola() {
        if (sancionesEnColaBD > 0) {
            sancionesEnColaBD--;
        }
    }
}