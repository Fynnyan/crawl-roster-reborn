package org.codecranachan.roster.domain.discord.bot

import discord4j.core.event.domain.Event
import discord4j.core.event.domain.lifecycle.ReadyEvent
import discord4j.core.`object`.entity.User
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

abstract class DiscordEventListener<T : Event> {
    abstract val logger: Logger
    abstract val eventType: Class<T>
    abstract fun handleEvent(event: T): Mono<Void>

    fun handleError(error: Throwable?): Mono<Void> {
        logger.error(LogMarkers.BOT, "Unable to process event {}", this.eventType.getSimpleName(), error)
        return Mono.empty()
    }
}

@Component
class ConnectionReadyEvent : DiscordEventListener<ReadyEvent>() {

    override val logger: Logger = LoggerFactory.getLogger(this::class.java)
    override val eventType: Class<ReadyEvent> = ReadyEvent::class.java

    override fun handleEvent(event: ReadyEvent): Mono<Void> {
        return Mono.fromRunnable {
            val bot: User = event.self
            val guilds = event.guilds.map { "guildId: ${it.id.asString()}" }.joinToString("\n")
            logger.info(LogMarkers.BOT, "Connected bot '{}'", bot.username)
            if (guilds.isNotEmpty()) logger.info(LogMarkers.BOT, "Connected to guilds:\n {}", guilds)
        }
    }
}