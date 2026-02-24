package com.guisaldo.bot.mala4rdo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestor de configuración del bot mediante JSON
 * Permite definir alias de comandos y roles administrativos
 */
public class Config {
    private static final String CONFIG_FILE = "config.json";
    private static ConfigData configData;
    private static Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Carga la configuración desde el archivo JSON
     * Si no existe, crea uno por defecto
     */
    public static void cargarConfig() {
        File file = new File(CONFIG_FILE);
        
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                configData = gson.fromJson(reader, ConfigData.class);
                Log.info("Configuración cargada desde " + CONFIG_FILE);
            } catch (IOException e) {
                Log.info("Error al cargar configuración: " + e.getMessage());
                crearConfigPorDefecto();
            }
        } else {
            crearConfigPorDefecto();
        }
    }

    /**
     * Crea un archivo de configuración por defecto
     */
    private static void crearConfigPorDefecto() {
        configData = new ConfigData();
        
        // Alias de comandos por defecto
        configData.comandos.put("-ban", "BAN");
        configData.comandos.put("-b", "BAN");
        configData.comandos.put("-kick", "KICK");
        configData.comandos.put("-k", "KICK");
        configData.comandos.put("-mute", "MUTE");
        configData.comandos.put("-m", "MUTE");
        configData.comandos.put("-warn", "WARN");
        configData.comandos.put("-w", "WARN");
        configData.comandos.put("-sh", "HISTORIAL_USUARIO");
        configData.comandos.put("-sanctionhistory", "HISTORIAL_USUARIO");
        configData.comandos.put("-shs", "HISTORIAL_MODERADOR");
        configData.comandos.put("-helloworld", "TEST");
        
        // Mensajes personalizables
        configData.mensajes.put("sin_permisos", "❌ No tienes permisos para usar este comando");
        configData.mensajes.put("menciona_usuario", "❌ Menciona a un usuario");
        configData.mensajes.put("sin_razon", "Sin razón");
        configData.mensajes.put("baneado", "Baneado");
        configData.mensajes.put("expulsado", "Expulsado");
        configData.mensajes.put("silenciado", "Silenciado");
        configData.mensajes.put("advertido", "Advertido");
        
        guardarConfig();
        Log.info("Archivo de configuración por defecto creado: " + CONFIG_FILE);
    }

    /**
     * Guarda la configuración actual en el archivo JSON
     */
    public static void guardarConfig() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            gson.toJson(configData, writer);
            Log.info("Configuración guardada en " + CONFIG_FILE);
        } catch (IOException e) {
            Log.info("Error al guardar configuración: " + e.getMessage());
        }
    }

    /**
     * Obtiene el tipo de comando basado en el alias
     */
    public static String obtenerTipoComando(String alias) {
        return configData.comandos.getOrDefault(alias.toLowerCase(), null);
    }

    /**
     * Obtiene un mensaje personalizado
     */
    public static String obtenerMensaje(String clave) {
        return configData.mensajes.getOrDefault(clave, "");
    }

    /**
     * Obtiene la lista de IDs de roles administradores
     */
    public static java.util.List<String> obtenerRolesAdmin() {
        return configData.rolesAdmin;
    }

    /**
     * Verifica si un rol es administrador
     */
    public static boolean esRolAdmin(String rolId) {
        return configData.rolesAdmin.contains(rolId);
    }

    /**
     * Añade un alias de comando
     */
    public static void agregarAlias(String alias, String comando) {
        configData.comandos.put(alias.toLowerCase(), comando);
        guardarConfig();
        Log.info("Alias añadido: " + alias + " -> " + comando);
    }

    /**
     * Elimina un alias de comando
     */
    public static void eliminarAlias(String alias) {
        configData.comandos.remove(alias.toLowerCase());
        guardarConfig();
        Log.info("Alias eliminado: " + alias);
    }

    /**
     * Obtiene todos los alias de un comando
     */
    public static java.util.List<String> obtenerAliases(String comando) {
        java.util.List<String> aliases = new java.util.ArrayList<>();
        for (Map.Entry<String, String> entry : configData.comandos.entrySet()) {
            if (entry.getValue().equals(comando)) {
                aliases.add(entry.getKey());
            }
        }
        return aliases;
    }

    /**
     * Clase interna para almacenar los datos del JSON
     */
    public static class ConfigData {
        public Map<String, String> comandos = new HashMap<>();
        public Map<String, String> mensajes = new HashMap<>();
        public java.util.List<String> rolesAdmin = new java.util.ArrayList<>();
        
        // Información del servidor
        public String nombreServidor = "Mi Servidor";
        public String prefijo = "-";
    }
}