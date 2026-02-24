package com.guisaldo.bot.mala4rdo;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

/**
 * Escuchador de eventos generales y comandos básicos.
 * General event listener and basic commands.
 */
public class MyListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        // Ignorar mensajes de otros bots
        // Ignore messages from other bots
        if (event.getAuthor().isBot()) return;

        long startTime = System.currentTimeMillis();
        String messageSent = event.getMessage().getContentRaw();

        // Comando de prueba de conectividad
        // Connectivity test command
        if (messageSent.equalsIgnoreCase("-helloworld")) {
            event.getChannel().sendMessage("Hello World! 🌍").queue(response -> {
                // Calcular latencia y registrar el comando
                // Calculate latency and log the command
                long latency = System.currentTimeMillis() - startTime;
                Log.command(event.getAuthor().getName(), "-helloworld", latency);
            });
        }
    }
}