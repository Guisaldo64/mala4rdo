package com.guisaldo.bot.mala4rdo;

import java.io.FileInputStream;
import java.util.Properties;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Main {
    public static void main(String[] args) {
        // Cargar configuración del bot
        Config.cargarConfig();
        
        // Iniciar sincronizador de BD
        Log.info("Inicializando sistema de multitarea...");
        SincronizadorBD.iniciarSincronizacion();
        
        Properties prop = new Properties();
        try {
            prop.load(new FileInputStream("config.properties"));
            String token = prop.getProperty("BOT_TOKEN");

            JDABuilder builder = JDABuilder.createDefault(token);
            
            // Habilitar intenciones necesarias
            builder.enableIntents(GatewayIntent.MESSAGE_CONTENT);
            builder.enableIntents(GatewayIntent.GUILD_MESSAGES);
            builder.enableIntents(GatewayIntent.DIRECT_MESSAGES);
            
            // Registrar los listeners
            builder.addEventListeners(
                new MyListener(), 
                new ModerationCommands(),
                new ConfigCommands()
            );
            
            builder.build().awaitReady();
            
            Log.exito("Sistema Mala4rdo iniciado con éxito.");
            Log.info("Estado de hilos: " + TaskManager.obtenerEstadoHilos());
            
            // Hook para detener gracefully
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                Log.info("Cerrando aplicación...");
                TaskManager.detenerTodos();
                Log.info("Adiós!");
            }));
            
        } catch (Exception e) {
            Log.error("Fallo crítico en el inicio: " + e.getMessage());
            TaskManager.detenerTodos();
        }
    }
}