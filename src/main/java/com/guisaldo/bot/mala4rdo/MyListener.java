package com.guisaldo.bot.mala4rdo;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

/**
 * Escuchador de eventos generales y comandos básicos
 */
public class MyListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        // Ignorar mensajes de otros bots
        if (event.getAuthor().isBot()) return;

        long startTime = System.currentTimeMillis();
        String messageSent = event.getMessage().getContentRaw();

        // Comando de prueba de conectividad
        if (messageSent.equalsIgnoreCase("-helloworld")) {
            event.getChannel().sendMessage("Hola Mundo! 🌍").queue(response -> {
                // Calcular latencia y registrar el comando
                long latency = System.currentTimeMillis() - startTime;
                Log.command(event.getAuthor().getName(), "-helloworld", latency);
            });
        }
    }
}