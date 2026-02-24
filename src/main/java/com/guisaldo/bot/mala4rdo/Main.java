package com.guisaldo.bot.mala4rdo;

import java.io.FileInputStream;
import java.util.Properties;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Main {
    public static void main(String[] args) {
        Properties prop = new Properties();
        try {
            // Cargar configuración desde el archivo externo
            // Load configuration from external file
            prop.load(new FileInputStream("config.properties"));
            String token = prop.getProperty("BOT_TOKEN");

            // Configuración inicial del bot (JDA)
            // Initial bot setup (JDA)
            JDABuilder builder = JDABuilder.createDefault(token);
            
            // Habilitar intención para leer contenido de mensajes
            // Enable intent to read message content
            builder.enableIntents(GatewayIntent.MESSAGE_CONTENT);
            
            // Registrar los controladores de eventos (Listeners) una sola vez
            // Register event handlers (Listeners) only once
            builder.addEventListeners(new MyListener(), new ModerationCommands());
            
            // Construir la conexión y esperar a que esté lista
            // Build the connection and wait until ready
            builder.build().awaitReady();
            
            // Registro de inicio exitoso
            // Successful startup log
            Log.info("Sistema Mala4rdo iniciado con éxito. / Mala4rdo system started successfully.");
            
        } catch (Exception e) {
            // Manejo de errores críticos en el arranque
            // Critical startup error handling
            Log.info("Fallo crítico en el inicio / Critical failure at startup: " + e.getMessage());
        }
    }
}