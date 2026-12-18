package org.codecranachan.roster.domain.discord.bot

import discord4j.core.event.domain.Event
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.codecranachan.roster.infrastrucutre.SpringProfiles.ENABLE_GENERIC_DISCORD_EVENTS
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

/**
 * Generic event handler for Discord events that are not handled by other event handlers.
 * To be used for debugging.
 */
@Component
@Profile(ENABLE_GENERIC_DISCORD_EVENTS)
class GenericEventHandler : DiscordEventListener<Event>() {

    override val logger: Logger = LoggerFactory.getLogger(this::class.java)
    override val eventType: Class<Event> = Event::class.java

    override fun handleEvent(event: Event): Mono<Void> {
        return Mono.fromRunnable {
            logger.info(LogMarkers.BOT, "Event '{}' content:\n{}", event.javaClass.name, event.toString())
        }
    }
}