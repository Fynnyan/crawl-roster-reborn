package org.codecranachan.roster.domain.discord.bot

import discord4j.core.DiscordClientBuilder
import discord4j.core.GatewayDiscordClient
import discord4j.core.event.domain.Event
import jakarta.annotation.PostConstruct
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class DiscordBotConfiguration {

    @Value("\${$BOT_TOKEN_PROPERTY}")
    private val token: String? = null

    @PostConstruct
    fun init() {
        if (token.isNullOrBlank()) logger.info(LogMarkers.BOT, "Discord bot token is not set, bot is disabled!")
    }

    @Bean
    @ConditionalOnExpression("'\${$BOT_TOKEN_PROPERTY}' != null && !'\${$BOT_TOKEN_PROPERTY}'.isBlank()")
    fun <E : Event> gatewayDiscordClient(discordEventListeners: List<DiscordEventListener<E>>): GatewayDiscordClient? {
        logger.info(LogMarkers.BOT, "Bot connecting to discord gateway...")
        val gatewayClient = DiscordClientBuilder.create(token!!).build().login().block()
        if (gatewayClient != null) {
            discordEventListeners.forEach { listener ->
                gatewayClient
                    .on(listener.eventType)
                    .flatMap(listener::handleEvent)
                    .onErrorResume(listener::handleError)
                    .subscribe()
            }

            gatewayClient.onDisconnect().block()

            logger.info(LogMarkers.BOT, "Bot disconnected from discord gateway.")
        } else {
            logger.error(LogMarkers.BOT, "Connecting to the discord gateway failed!")
        }
        return gatewayClient
    }

    companion object {
        const val BOT_TOKEN_PROPERTY = "roster.discord.bot.token"

        private val logger: Logger = LoggerFactory.getLogger(DiscordBotConfiguration::class.java)
    }
}

