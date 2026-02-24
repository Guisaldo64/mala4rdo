package com.guisaldo.bot.mala4rdo;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Controlador de comandos de moderación y historial de sanciones
 */
public class ModerationCommands extends ListenerAdapter {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) {
            return;
        }

        String[] args = event.getMessage().getContentRaw().split("\\s+");
        String command = args[0].toLowerCase();

        // Obtener el tipo de comando desde la configuración
        String tipoComando = Config.obtenerTipoComando(command);

        if (tipoComando == null) {
            return;
        }

        // Registrar comando detectado
        Log.comandoDetalle(event.getAuthor().getName(), command, tipoComando, "Detectado");

        // Verificar si el usuario tiene permisos de moderador
        if (!event.getMember().hasPermission(Permission.MODERATE_MEMBERS)) {
            Log.permisos(event.getAuthor().getName(), "MODERATE_MEMBERS", false);
            event.getChannel().sendMessage(Config.obtenerMensaje("sin_permisos")).queue();
            return;
        }

        Log.permisos(event.getAuthor().getName(), "MODERATE_MEMBERS", true);

        // Procesar comandos según su tipo
        switch (tipoComando) {
            case "BAN":
                Log.evento("COMANDO", "Ejecutando BAN");
                ejecutarSancion(event, args, "BAN");
                break;
            case "KICK":
                Log.evento("COMANDO", "Ejecutando KICK");
                ejecutarSancion(event, args, "KICK");
                break;
            case "MUTE":
                Log.evento("COMANDO", "Ejecutando MUTE");
                ejecutarSancion(event, args, "MUTE");
                break;
            case "WARN":
                Log.evento("COMANDO", "Ejecutando WARN");
                ejecutarSancion(event, args, "WARN");
                break;
            case "HISTORIAL_USUARIO":
                Log.evento("COMANDO", "Consultando historial de usuario");
                if (args.length < 2) {
                    event.getChannel().sendMessage("❌ Uso: `" + command + " <usuario_id>`").queue();
                    return;
                }
                mostrarSancionesUsuario(event, args[1]);
                break;
            case "HISTORIAL_MODERADOR":
                Log.evento("COMANDO", "Consultando historial de moderador");
                if (args.length < 2) {
                    event.getChannel().sendMessage("❌ Uso: `" + command + " <moderador_id>`").queue();
                    return;
                }
                mostrarSancionesModerador(event, args[1]);
                break;
            case "TEST":
                Log.evento("COMANDO", "Ejecutando TEST (HelloWorld)");
                event.getChannel().sendMessage("Hola Mundo! 🌍").queue(response -> {
                    long latency = System.currentTimeMillis();
                    Log.command(event.getAuthor().getName(), command, latency);
                });
                break;
        }
    }

    /**
     * Ejecuta una sanción (Ban, Kick, Mute, Warn)
     */
    private void ejecutarSancion(MessageReceivedEvent event, String[] args, String tipo) {
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            Log.advertencia("Usuario: " + event.getAuthor().getName() + " - No mencionó a un usuario para " + tipo);
            event.getChannel().sendMessage(Config.obtenerMensaje("menciona_usuario")).queue();
            return;
        }

        Member target = event.getMessage().getMentions().getMembers().get(0);
        String razon = args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : Config.obtenerMensaje("sin_razon");

        String tName = target.getUser().getName();
        String tId = target.getId();
        String sName = event.getAuthor().getName();
        String sId = event.getAuthor().getId();
        String serverName = event.getGuild().getName();
        String hora = LocalDateTime.now().format(formatter);

        Log.comandoDetalle(sName, tipo, "Sanción", "Target: " + tName + " | Razón: " + razon);

        switch (tipo) {
            case "BAN":
                target.ban(0, TimeUnit.DAYS).reason(razon).queue(
                        success -> {
                            confirmarYLogear(event, Config.obtenerMensaje("baneado"), tName, tId, sName, sId, razon, "BAN");
                            Log.exito("BAN ejecutado: " + tName + " (" + tId + ")");
                        },
                        error -> Log.error("Error al ejecutar BAN: " + error.getMessage())
                );
                break;
            case "KICK":
                target.kick().reason(razon).queue(
                        success -> {
                            confirmarYLogear(event, Config.obtenerMensaje("expulsado"), tName, tId, sName, sId, razon, "KICK");
                            enviarNotificacionDM(target, "KICK", serverName, razon, hora, Color.RED);
                            Log.exito("KICK ejecutado: " + tName + " (" + tId + ")");
                        },
                        error -> Log.error("Error al ejecutar KICK: " + error.getMessage())
                );
                break;
            case "MUTE":
                target.timeoutFor(24, TimeUnit.HOURS).reason(razon).queue(
                        success -> {
                            confirmarYLogear(event, Config.obtenerMensaje("silenciado"), tName, tId, sName, sId, razon, "MUTE");
                            enviarNotificacionDM(target, "MUTE", serverName, razon, hora, Color.ORANGE);
                            Log.exito("MUTE ejecutado: " + tName + " (" + tId + ")");
                        },
                        error -> Log.error("Error al ejecutar MUTE: " + error.getMessage())
                );
                break;
            case "WARN":
                confirmarYLogear(event, Config.obtenerMensaje("advertido"), tName, tId, sName, sId, razon, "WARN");
                enviarNotificacionDM(target, "WARN", serverName, razon, hora, Color.YELLOW);
                Log.exito("WARN ejecutado: " + tName + " (" + tId + ")");
                break;
        }
    }

    /**
     * Envía una notificación embed privada al usuario
     */
    private void enviarNotificacionDM(Member target, String tipoSancion, String serverName, String razon, String hora, Color color) {
        String titulo, descripcion, duracion;

        switch (tipoSancion) {
            case "KICK":
                titulo = "❌ EXPULSIÓN";
                descripcion = "Has sido expulsado del servidor";
                duracion = "Inmediata";
                break;
            case "MUTE":
                titulo = "🔇 SILENCIAMIENTO";
                descripcion = "Has sido silenciado en el servidor";
                duracion = "24 horas";
                break;
            case "WARN":
                titulo = "⚠️ ADVERTENCIA";
                descripcion = "Has recibido una advertencia en el servidor";
                duracion = "Ninguna";
                break;
            default:
                return;
        }

        EmbedBuilder embed = new EmbedBuilder();
        embed.setTitle(titulo);
        embed.setDescription(descripcion);
        embed.setColor(color);

        embed.addField("📅 Fecha y Hora", hora, false);
        embed.addField("🏠 Servidor", serverName, false);
        embed.addField("⏱️ Duración", duracion, false);
        embed.addField("📋 Razón", razon, false);

        embed.setFooter("Sanción aplicada por el staff");
        embed.setTimestamp(java.time.Instant.now());

        target.getUser().openPrivateChannel().queue(
                privateChannel -> privateChannel.sendMessageEmbeds(embed.build()).queue(
                        success -> Log.dm(target.getUser().getName(), tipoSancion, "DM enviado correctamente"),
                        error -> Log.dm(target.getUser().getName(), tipoSancion, "Error al enviar DM: " + error.getMessage())
                ),
                error -> Log.dm(target.getUser().getName(), tipoSancion, "No se pudo abrir canal privado")
        );
    }

    /**
     * Confirma la acción en Discord y registra en Logs/BD
     */
    private void confirmarYLogear(MessageReceivedEvent event, String accion, String tName, String tId, String sName, String sId, String razon, String tipoLog) {
        event.getChannel().sendMessage("✅ **" + tName + "** ha sido " + accion + ".\n**Razón:** " + razon).queue();
        Log.registrarSancion(tipoLog, tId, tName, sId, sName, razon);
        DatabaseManager.registrarSancion(tipoLog, tId, tName, sId, razon);
    }

    // ==================== SECCIÓN DE HISTORIAL ====================
    /**
     * Muestra todas las sanciones recibidas por un usuario
     */
    private void mostrarSancionesUsuario(MessageReceivedEvent event, String usuarioId) {
        Log.evento("HISTORIAL", "Buscando sanciones del usuario: " + usuarioId);
        List<SancionRecord> sanciones = obtenerSancionesUsuario(usuarioId);

        if (sanciones.isEmpty()) {
            Log.info("Sin sanciones encontradas para usuario: " + usuarioId);
            event.getChannel().sendMessage("✅ El usuario **" + usuarioId + "** no tiene sanciones").queue();
            return;
        }

        Log.exito("Se encontraron " + sanciones.size() + " sanciones para el usuario: " + usuarioId);

        EmbedBuilder embed = new EmbedBuilder();
        embed.setTitle("📋 Historial de Sanciones");
        embed.setDescription("Usuario: **" + usuarioId + "**");
        embed.setColor(Color.RED);

        int contador = 1;
        for (SancionRecord sancion : sanciones) {
            String fieldValue = String.format(
                    "**Tipo:** %s\n"
                    + "**Razón:** %s\n"
                    + "**Moderador:** %s\n"
                    + "**Fecha:** %s",
                    sancion.tipo, sancion.razon, sancion.moderadorId, sancion.fecha
            );
            embed.addField("#" + contador + ": " + sancion.usuarioTag, fieldValue, false);
            contador++;
        }

        embed.setFooter("Total de sanciones: " + sanciones.size());
        event.getChannel().sendMessageEmbeds(embed.build()).queue();

        Log.evento("HISTORIAL", "Historial mostrado al usuario: " + event.getAuthor().getName());
    }

    /**
     * Muestra todas las sanciones realizadas por un moderador
     */
    private void mostrarSancionesModerador(MessageReceivedEvent event, String moderadorId) {
        Log.evento("HISTORIAL", "Buscando sanciones del moderador: " + moderadorId);
        List<SancionRecord> sanciones = obtenerSancionesModerador(moderadorId);

        if (sanciones.isEmpty()) {
            Log.info("Sin sanciones encontradas para moderador: " + moderadorId);
            event.getChannel().sendMessage("✅ El moderador **" + moderadorId + "** no ha realizado sanciones").queue();
            return;
        }

        Log.exito("Se encontraron " + sanciones.size() + " sanciones realizadas por el moderador: " + moderadorId);

        EmbedBuilder embed = new EmbedBuilder();
        embed.setTitle("📋 Sanciones Realizadas");
        embed.setDescription("Moderador: **" + moderadorId + "**");
        embed.setColor(Color.ORANGE);

        int contador = 1;
        for (SancionRecord sancion : sanciones) {
            String fieldValue = String.format(
                    "**Tipo:** %s\n"
                    + "**Sancionado:** %s (%s)\n"
                    + "**Razón:** %s\n"
                    + "**Fecha:** %s",
                    sancion.tipo, sancion.usuarioTag, sancion.usuarioId, sancion.razon, sancion.fecha
            );
            embed.addField("#" + contador + ": " + sancion.usuarioTag, fieldValue, false);
            contador++;
        }

        embed.setFooter("Total de sanciones realizadas: " + sanciones.size());
        event.getChannel().sendMessageEmbeds(embed.build()).queue();

        Log.evento("HISTORIAL", "Historial mostrado al usuario: " + event.getAuthor().getName());
    }

    /**
     * Obtiene todas las sanciones de un usuario desde la base de datos
     */
    private List<SancionRecord> obtenerSancionesUsuario(String usuarioId) {
        List<SancionRecord> sanciones = new ArrayList<>();
        String sql = "SELECT id, tipo, usuario_id, usuario_tag, moderador_id, razon, fecha FROM sanciones WHERE usuario_id = ? ORDER BY fecha DESC";

        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuarioId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                SancionRecord record = new SancionRecord(
                        rs.getInt("id"),
                        rs.getString("tipo"),
                        rs.getString("usuario_id"),
                        rs.getString("usuario_tag"),
                        rs.getString("moderador_id"),
                        rs.getString("razon"),
                        rs.getString("fecha")
                );
                sanciones.add(record);
            }

            Log.bdConexion("Éxito", "Consulta completada para usuario: " + usuarioId);

        } catch (SQLException e) {
            Log.error("Error SQL obteniendo sanciones del usuario: " + e.getMessage());
        }

        return sanciones;
    }

    /**
     * Obtiene todas las sanciones realizadas por un moderador desde la base de
     * datos
     */
    private List<SancionRecord> obtenerSancionesModerador(String moderadorId) {
        List<SancionRecord> sanciones = new ArrayList<>();
        String sql = "SELECT id, tipo, usuario_id, usuario_tag, moderador_id, razon, fecha FROM sanciones WHERE moderador_id = ? ORDER BY fecha DESC";

        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, moderadorId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                SancionRecord record = new SancionRecord(
                        rs.getInt("id"),
                        rs.getString("tipo"),
                        rs.getString("usuario_id"),
                        rs.getString("usuario_tag"),
                        rs.getString("moderador_id"),
                        rs.getString("razon"),
                        rs.getString("fecha")
                );
                sanciones.add(record);
            }

            Log.bdConexion("Éxito", "Consulta completada para moderador: " + moderadorId);

        } catch (SQLException e) {
            Log.error("Error SQL obteniendo sanciones del moderador: " + e.getMessage());
        }

        return sanciones;
    }

    /**
     * Clase interna para almacenar información de una sanción
     */
    public static class SancionRecord {

        public int id;
        public String tipo;
        public String usuarioId;
        public String usuarioTag;
        public String moderadorId;
        public String razon;
        public String fecha;

        public SancionRecord(int id, String tipo, String usuarioId, String usuarioTag, String moderadorId, String razon, String fecha) {
            this.id = id;
            this.tipo = tipo;
            this.usuarioId = usuarioId;
            this.usuarioTag = usuarioTag;
            this.moderadorId = moderadorId;
            this.razon = razon;
            this.fecha = fecha;
        }
    }
}
