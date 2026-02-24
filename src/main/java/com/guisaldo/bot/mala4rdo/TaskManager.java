package com.guisaldo.bot.mala4rdo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Gestor de tareas multihilo
 * Administra hilos para el bot y operaciones de base de datos
 */
public class TaskManager {
    
    // Pool de hilos para tareas de base de datos
    private static final ThreadPoolExecutor dbThreadPool = (ThreadPoolExecutor) Executors.newFixedThreadPool(2);
    
    // Hilo para el bot - usando ThreadPoolExecutor en lugar de SingleThreadExecutor
    private static final ThreadPoolExecutor botThreadPool = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
    
    // Hilo para tareas programadas (sincronización, limpiezas, etc)
    private static final ScheduledThreadPoolExecutor scheduledThreadPool = (ScheduledThreadPoolExecutor) Executors.newScheduledThreadPool(2);
    
    /**
     * Ejecuta una tarea de base de datos en un hilo separado
     */
    public static void ejecutarTareaBD(Runnable tarea) {
        dbThreadPool.execute(() -> {
            try {
                Log.evento("TAREA BD", "Iniciando tarea en hilo de base de datos");
                tarea.run();
                Log.evento("TAREA BD", "Tarea completada exitosamente");
            } catch (Exception e) {
                Log.error("Error en tarea de BD: " + e.getMessage());
            }
        });
    }
    
    /**
     * Ejecuta una tarea del bot en un hilo separado
     */
    public static void ejecutarTareaBot(Runnable tarea) {
        botThreadPool.execute(() -> {
            try {
                Log.evento("TAREA BOT", "Iniciando tarea en hilo del bot");
                tarea.run();
                Log.evento("TAREA BOT", "Tarea completada exitosamente");
            } catch (Exception e) {
                Log.error("Error en tarea del bot: " + e.getMessage());
            }
        });
    }
    
    /**
     * Ejecuta una tarea periódica (cada X segundos/minutos)
     */
    public static void ejecutarTarePeriodica(Runnable tarea, long delay, long period, TimeUnit unit) {
        scheduledThreadPool.scheduleAtFixedRate(() -> {
            try {
                Log.evento("TAREA PERIÓDICA", "Ejecutando tarea programada");
                tarea.run();
            } catch (Exception e) {
                Log.error("Error en tarea periódica: " + e.getMessage());
            }
        }, delay, period, unit);
    }
    
    /**
     * Ejecuta una tarea con retraso (después de X segundos/minutos)
     */
    public static void ejecutarTareaConRetraso(Runnable tarea, long delay, TimeUnit unit) {
        scheduledThreadPool.schedule(() -> {
            try {
                Log.evento("TAREA CON RETRASO", "Ejecutando tarea programada con retraso");
                tarea.run();
            } catch (Exception e) {
                Log.error("Error en tarea con retraso: " + e.getMessage());
            }
        }, delay, unit);
    }
    
    /**
     * Detiene todos los hilos de forma segura
     */
    public static void detenerTodos() {
        Log.info("Deteniendo TaskManager...");
        
        dbThreadPool.shutdown();
        botThreadPool.shutdown();
        scheduledThreadPool.shutdown();
        
        try {
            if (!dbThreadPool.awaitTermination(10, TimeUnit.SECONDS)) {
                dbThreadPool.shutdownNow();
            }
            if (!botThreadPool.awaitTermination(10, TimeUnit.SECONDS)) {
                botThreadPool.shutdownNow();
            }
            if (!scheduledThreadPool.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduledThreadPool.shutdownNow();
            }
            Log.exito("TaskManager detenido correctamente");
        } catch (InterruptedException e) {
            Log.error("Error al detener TaskManager: " + e.getMessage());
            dbThreadPool.shutdownNow();
            botThreadPool.shutdownNow();
            scheduledThreadPool.shutdownNow();
        }
    }
    
    /**
     * Obtiene información del estado de los hilos
     */
    public static String obtenerEstadoHilos() {
        int bdActivos = dbThreadPool.getActiveCount();
        int botActivos = botThreadPool.getActiveCount();
        int tareasEnCola = scheduledThreadPool.getQueue().size();
        
        return String.format(
            "BD Activos: %d | Bot Activos: %d | Programadas: %d",
            bdActivos, botActivos, tareasEnCola
        );
    }

    /**
     * Obtiene estadísticas detalladas de los hilos
     */
    public static void mostrarEstadisticas() {
        Log.info("=== ESTADÍSTICAS DE HILOS ===");
        Log.info("BD - Activos: " + dbThreadPool.getActiveCount() + " | Tareas: " + dbThreadPool.getTaskCount() + " | Completadas: " + dbThreadPool.getCompletedTaskCount());
        Log.info("BOT - Activos: " + botThreadPool.getActiveCount() + " | Tareas: " + botThreadPool.getTaskCount() + " | Completadas: " + botThreadPool.getCompletedTaskCount());
        Log.info("PROGRAMADAS - Pendientes: " + scheduledThreadPool.getQueue().size() + " | Completadas: " + scheduledThreadPool.getCompletedTaskCount());
    }
}