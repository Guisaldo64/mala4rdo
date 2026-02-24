package com.guisaldo.bot.mala4rdo;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.utils.FileUpload;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;

/**
 * Controlador de comandos de configuración del bot
 * Permite importar, exportar y recargar archivos de configuración
 */
public class ConfigCommands extends ListenerAdapter {

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String[] args = event.getMessage().getContentRaw().split("\\s+");
        String command = args[0].toLowerCase();

        String tipoComando = Config.obtenerTipoComando(command);
        
        if (tipoComando == null) {
            return;
        }

        if (!event.getMember().hasPermission(Permission.ADMINISTRATOR)) {
            Log.permisos(event.getAuthor().getName(), "ADMINISTRATOR", false);
            event.getChannel().sendMessage("❌ No tienes permisos de administrador para usar este comando").queue();
            return;
        }

        Log.permisos(event.getAuthor().getName(), "ADMINISTRATOR", true);

        switch (tipoComando) {
            case "EXPORTAR_CONFIG":
                exportarConfiguracion(event);
                break;
            case "IMPORTAR_CONFIG":
                importarConfiguracion(event);
                break;
            case "RECARGAR_CONFIG":
                recargarConfiguracion(event);
                break;
        }
    }

    /**
     * Exporta (descarga) el archivo config.json
     */
    private void exportarConfiguracion(MessageReceivedEvent event) {
        File configFile = new File("config.json");
        
        if (!configFile.exists()) {
            Log.error("Intento de exportar config.json pero el archivo no existe");
            event.getChannel().sendMessage("❌ No existe el archivo config.json").queue();
            return;
        }

        Log.evento("EXPORTAR", "Iniciando exportación de config.json por: " + event.getAuthor().getName());

        event.getChannel().sendMessage("📤 Aquí está el JSON:")
            .addFiles(FileUpload.fromData(configFile))
            .queue(
                success -> Log.exportarConfig(event.getAuthor().getName(), "Exitosa"),
                error -> {
                    Log.error("Error al exportar la configuración: " + error.getMessage());
                    event.getChannel().sendMessage("❌ Error al exportar la configuración: " + error.getMessage()).queue();
                }
            );
    }

    /**
     * Importa (carga) un nuevo archivo config.json
     */
    private void importarConfiguracion(MessageReceivedEvent event) {
        if (event.getMessage().getAttachments().isEmpty()) {
            Log.advertencia("Intento de importar sin adjuntar archivo por: " + event.getAuthor().getName());
            event.getChannel().sendMessage("❌ Debes adjuntar un archivo config.json").queue();
            return;
        }

        var attachment = event.getMessage().getAttachments().get(0);
        
        if (!attachment.getFileName().equalsIgnoreCase("config.json")) {
            Log.advertencia("Intento de importar archivo incorrecto: " + attachment.getFileName() + " por: " + event.getAuthor().getName());
            event.getChannel().sendMessage("❌ El archivo debe llamarse exactamente 'config.json'").queue();
            return;
        }

        Log.evento("IMPORTAR", "Iniciando importación de config.json por: " + event.getAuthor().getName());

        EmbedBuilder procesando = new EmbedBuilder();
        procesando.setTitle("⏳ Procesando Importación");
        procesando.setDescription("Descargando y validando archivo...");
        procesando.setColor(Color.YELLOW);
        procesando.setFooter("Por favor espera...");

        event.getChannel().sendMessageEmbeds(procesando.build()).queue(message -> {
            new Thread(() -> {
                try {
                    Log.info("Descargando archivo desde URL del attachment");
                    URL url = new URL(attachment.getUrl());
                    InputStream inputStream = url.openStream();
                    
                    Log.info("Guardando archivo config.json");
                    File configFile = new File("config.json");
                    FileOutputStream outputStream = new FileOutputStream(configFile);
                    
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                    
                    inputStream.close();
                    outputStream.close();
                    
                    Log.info("Recargando configuración del bot");
                    Config.cargarConfig();
                    
                    EmbedBuilder exito = new EmbedBuilder();
                    exito.setTitle("✅ Importación Exitosa");
                    exito.setDescription("El archivo config.json ha sido importado correctamente");
                    exito.setColor(Color.GREEN);
                    exito.addField("📁 Archivo", "config.json", false);
                    exito.addField("⚙️ Estado", "Configuración actualizada", false);
                    exito.addField("👤 Realizado por", event.getAuthor().getName(), false);
                    exito.setFooter("La configuración está en efecto inmediatamente");
                    exito.setTimestamp(java.time.Instant.now());

                    message.editMessageEmbeds(exito.build()).queue();
                    Log.importarConfig(event.getAuthor().getName(), "Exitosa", "config.json cargado correctamente");
                    event.getChannel().sendMessage("✅ El bot ha actualizado su configuración correctamente").queue();
                    
                } catch (Exception error) {
                    Log.error("Error durante importación de config.json: " + error.getMessage());
                    
                    EmbedBuilder errorEmbed = new EmbedBuilder();
                    errorEmbed.setTitle("❌ Error en Importación");
                    errorEmbed.setDescription("No se pudo importar el archivo");
                    errorEmbed.setColor(Color.RED);
                    errorEmbed.addField("📋 Detalle", error.getMessage(), false);
                    errorEmbed.setFooter("Contacta al desarrollador si el problema persiste");

                    message.editMessageEmbeds(errorEmbed.build()).queue();
                    Log.importarConfig(event.getAuthor().getName(), "Error", error.getMessage());
                }
            }).start();
        });
    }

    /**
     * Recarga la configuración sin reiniciar el bot
     * Útil después de editar manualmente el config.json
     */
    private void recargarConfiguracion(MessageReceivedEvent event) {
        Log.evento("RECARGAR", "Iniciando recarga de configuración por: " + event.getAuthor().getName());

        EmbedBuilder procesando = new EmbedBuilder();
        procesando.setTitle("🔄 Recargando Configuración");
        procesando.setDescription("Por favor espera...");
        procesando.setColor(Color.YELLOW);
        procesando.setFooter("Recargar sin reiniciar el bot");

        event.getChannel().sendMessageEmbeds(procesando.build()).queue(message -> {
            try {
                // Recargar la configuración
                Log.info("Recargando config.json desde disco");
                Config.cargarConfig();
                
                // Crear embed de éxito
                EmbedBuilder exito = new EmbedBuilder();
                exito.setTitle("✅ Recarga Exitosa");
                exito.setDescription("La configuración ha sido recargada sin reiniciar el bot");
                exito.setColor(Color.GREEN);
                exito.addField("⚙️ Estado", "Configuración actualizada", false);
                exito.addField("👤 Realizado por", event.getAuthor().getName(), false);
                exito.addField("📋 Nota", "Los cambios están activos inmediatamente", false);
                exito.setFooter("No fue necesario reiniciar el bot");
                exito.setTimestamp(java.time.Instant.now());

                message.editMessageEmbeds(exito.build()).queue();
                Log.exito("Configuración recargada exitosamente por: " + event.getAuthor().getName());
                event.getChannel().sendMessage("✅ Configuración recargada correctamente sin reiniciar el bot").queue();
                
            } catch (Exception error) {
                Log.error("Error durante recarga de configuración: " + error.getMessage());
                
                EmbedBuilder errorEmbed = new EmbedBuilder();
                errorEmbed.setTitle("❌ Error en Recarga");
                errorEmbed.setDescription("No se pudo recargar la configuración");
                errorEmbed.setColor(Color.RED);
                errorEmbed.addField("📋 Detalle", error.getMessage(), false);
                errorEmbed.setFooter("Contacta al desarrollador si el problema persiste");

                message.editMessageEmbeds(errorEmbed.build()).queue();
            }
        });
    }
}