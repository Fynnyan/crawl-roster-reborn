package org.codecranachan.roster.domain.discord.bot

import discord4j.core.event.domain.guild.GuildCreateEvent
import discord4j.core.event.domain.guild.GuildDeleteEvent
import discord4j.core.event.domain.guild.GuildUpdateEvent
import org.codecranachan.roster.domain.discord.DiscordGuild
import org.codecranachan.roster.domain.discord.Snowflake.Companion.toDomainSnowflake
import org.codecranachan.roster.domain.guild.GuildService
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

/**
 * Handler for [GuildCreateEvent]
 *
 * Event is emitted when:
 * * After the bot connects to Discord (after ReadyEvent is dispatched), this event will be dispatched for all guilds the bot is in on this shard.
 * * After an outage (in which many guild deletes will be dispatched), this event will be dispatched as guilds become available again.
 * * When the bot is added to a guild.
 */
@Component
class GuildCreateEventHandler(
    private val guildService: GuildService
) : DiscordEventListener<GuildCreateEvent>() {

    override val logger: Logger = LoggerFactory.getLogger(this.javaClass)
    override val eventType = GuildCreateEvent::class.java

    override fun handleEvent(event: GuildCreateEvent): Mono<Void> {
        return Mono.fromRunnable {

            val maybeGuild = guildService.findGuildByDiscordId(event.guild.id.toDomainSnowflake())
            if (maybeGuild != null) {
                if (maybeGuild.isLinked) logger.info(LogMarkers.BOT, "Ignore event, guild {} is already linked", maybeGuild.guildId)
                else guildService.linkGuild(maybeGuild.discordId)
            } else {
                logger.info(LogMarkers.BOT, "Received 'GuildCreateEvent' for unknown guild {}", event.guild.id)

                val newGuild = DiscordGuild(
                    name = event.guild.name,
                    discordId = event.guild.id.toDomainSnowflake()
                )

                guildService.createGuild(newGuild)
            }
        }
    }
}

/**
 * Handler for [GuildUpdateEvent]
 *
 * Event is emitted when:
 * * A guild is updated.
 */
@Component
class GuildUpdateEventHandler(
    private val guildService: GuildService
) : DiscordEventListener<GuildUpdateEvent>() {

    override val logger: Logger = LoggerFactory.getLogger(this.javaClass)
    override val eventType = GuildUpdateEvent::class.java

    override fun handleEvent(event: GuildUpdateEvent): Mono<Void> {
        return Mono.fromRunnable {

            val discordGuildId = event.current.id.toDomainSnowflake()

            val maybeGuild = guildService.findGuildByDiscordId(discordGuildId)
            when {
                maybeGuild != null && maybeGuild.isLinked -> {
                    logger.info(LogMarkers.BOT, "Process update for guild {}", maybeGuild.guildId)
                    val update = DiscordGuild(
                        discordId = discordGuildId,
                        name = event.current.name,
                    )

                    if (update.name != maybeGuild.guildName) {
                        guildService.updateGuild(update)
                    }
                }
                else -> {
                    logger.info(LogMarkers.BOT, "Received 'GuildUpdateEvent' for unknown or unlinked guild {}", discordGuildId)
                }
            }
        }
    }
}

/**
 * Handler for [GuildDeleteEvent]
 *
 * Event is emitted when:
 * * The bot is kicked from or leaves a guild.
 * * A guild becomes unavailable during an outage.
 */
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
                    guildService.unlinkGuild(event.guildId.toDomainSnowflake())
                }
            }
        }
    }
}