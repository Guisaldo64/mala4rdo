package com.guisaldo.bot.mala4rdo;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import java.util.concurrent.TimeUnit;

/**
 * Controlador de comandos de moderación (Ban, Kick, Mute, Warn).
 * Moderation commands handler (Ban, Kick, Mute, Warn).
 */
public class ModerationCommands extends ListenerAdapter {

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String[] args = event.getMessage().getContentRaw().split("\\s+");
        String command = args[0].toLowerCase();

        // Verificar si el usuario tiene permisos de moderador
        // Check if the user has moderator permissions
        if (!event.getMember().hasPermission(Permission.MODERATE_MEMBERS)) return;

        switch (command) {
            case "-ban":
                ejecutarSancion(event, args, "BAN");
                break;
            case "-kick":
                ejecutarSancion(event, args, "KICK");
                break;
            case "-mute":
                ejecutarSancion(event, args, "MUTE");
                break;
            case "-warn":
                ejecutarSancion(event, args, "WARN");
                break;
        }
    }

    private void ejecutarSancion(MessageReceivedEvent event, String[] args, String tipo) {
        // Validar mención de usuario
        // Validate user mention
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("❌ Menciona a un usuario / Mention a user").queue();
            return;
        }

        Member target = event.getMessage().getMentions().getMembers().get(0);
        String razon = args.length > 2 ? String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length)) : "Sin razón / No reason";
        
        String tName = target.getUser().getName();
        String tId = target.getId();
        String sName = event.getAuthor().getName();
        String sId = event.getAuthor().getId();

        // Ejecutar acción según el tipo
        // Execute action based on type
        switch (tipo) {
            case "BAN":
                target.ban(0, TimeUnit.DAYS).reason(razon).queue(
                    success -> confirmarYLogear(event, "Baneado / Banned", tName, tId, sName, sId, razon, "BAN")
                );
                break;
            case "KICK":
                target.kick().reason(razon).queue(
                    success -> confirmarYLogear(event, "Expulsado / Kicked", tName, tId, sName, sId, razon, "KICK")
                );
                break;
            case "MUTE":
                target.timeoutFor(24, TimeUnit.HOURS).reason(razon).queue(
                    success -> confirmarYLogear(event, "Silenciado / Muted", tName, tId, sName, sId, razon, "MUTE")
                );
                break;
            case "WARN":
                confirmarYLogear(event, "Advertido / Warned", tName, tId, sName, sId, razon, "WARN");
                break;
        }
    }

    private void confirmarYLogear(MessageReceivedEvent event, String accion, String tName, String tId, String sName, String sId, String razon, String tipoLog) {
        // Confirmar en Discord y registrar en Logs/DB
        // Confirm on Discord and record in Logs/DB
        event.getChannel().sendMessage("✅ **" + tName + "** ha sido " + accion + ".\n**Razón:** " + razon).queue();
        Log.registrarSancion(tipoLog, tId, tName, sId, sName, razon);
        DatabaseManager.registrarSancion(tipoLog, tId, tName, sId, razon);
    }
}