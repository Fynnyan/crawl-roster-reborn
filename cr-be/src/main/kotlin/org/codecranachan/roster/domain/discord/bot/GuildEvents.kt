package org.codecranachan.roster.domain.discord.bot

import discord4j.core.event.domain.guild.GuildDeleteEvent
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.guild.GuildService
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

@Component
class GuildDeletedEventHandler(
    private val guildService: GuildService
) : DiscordEventListener<GuildDeleteEvent>() {

    override val logger: Logger = LoggerFactory.getLogger(this.javaClass)
    override val eventType = GuildDeleteEvent::class.java

    override fun handleEvent(event: GuildDeleteEvent): Mono<Void> {
        return Mono.fromRunnable {
            when (event.isUnavailable) {
                true -> logger.info(LogMarkers.BOT, "Guild is not available in discord, not able to receive events")
                false -> {
                    logger.info(LogMarkers.BOT, "Guild disconnected the bot - unlink the guild")
                    guildService.unlinkGuild(Snowflake.fromDiscordSnowflake(event.guildId))
                }
            }
        }
    }
}