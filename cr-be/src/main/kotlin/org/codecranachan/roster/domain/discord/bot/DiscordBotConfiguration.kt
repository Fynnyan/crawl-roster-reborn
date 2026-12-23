package org.codecranachan.roster.domain.discord.bot

import discord4j.core.DiscordClientBuilder
import discord4j.core.GatewayDiscordClient
import jakarta.annotation.PostConstruct
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization
import org.springframework.context.SmartLifecycle
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component
import reactor.core.Disposable
import reactor.core.Disposables
import java.time.Duration


@Configuration
class DiscordBotConfiguration {

    @Value($$"${$$BOT_TOKEN_PROPERTY}")
    private val token: String? = null

    @PostConstruct
    fun init() {
        if (token.isNullOrBlank()) logger.info(LogMarkers.BOT, "Discord bot token is not set, bot is disabled!")
    }

    /**
     * Bean to create the gateway client.
     * Event subscription, and the logout on shutdown are handled [DiscordEventSubscriber], so disable the `destroyMethod`.
     */
    @Bean(destroyMethod = "")
    @ConditionalOnExpression(BOT_ENABLED_EXPRESSION)
    @DependsOnDatabaseInitialization
    fun gatewayDiscordClient(): GatewayDiscordClient {
        logger.info(LogMarkers.BOT, "Bot connecting to discord gateway...")
        return DiscordClientBuilder.create(token!!).build().login().block()!!
    }

    companion object {
        const val BOT_TOKEN_PROPERTY = "roster.discord.bot.token"
        const val BOT_ENABLED_EXPRESSION =
            $$"'${$$BOT_TOKEN_PROPERTY}' != null && !'${$$BOT_TOKEN_PROPERTY}'.isBlank()"

        private val logger: Logger = LoggerFactory.getLogger(DiscordBotConfiguration::class.java)
    }
}

@Component
@ConditionalOnExpression(DiscordBotConfiguration.BOT_ENABLED_EXPRESSION)
class DiscordEventSubscriber(
    private val gatewayClient: GatewayDiscordClient,
    private val discordEventListeners: List<DiscordEventListener<*>>,
) : SmartLifecycle {

    private val disposables = Disposables.composite()
    private var disconnectDisposable: Disposable? = null

    @Volatile
    private var running = false

    override fun start() {
        discordEventListeners.forEach { listener ->
            gatewayClient.on(listener.eventType)
                // handle errors per event, so a single failing event does not terminate the subscription.
                .flatMap { event -> listener.handleEvent(event).onErrorResume(listener::handleError) }
                .subscribe()
                .apply { disposables.add(this) }
        }

        // kept separately, so it is still active while logging out on shutdown
        disconnectDisposable = gatewayClient.onDisconnect().subscribe(null, null) {
            logger.info(LogMarkers.BOT, "Bot disconnected from discord gateway.")
        }

        running = true
    }

    override fun stop() {
        logger.info(LogMarkers.BOT, "Stopping the discord bot and logging out of the gateway...")
        disposables.dispose()

        gatewayClient.logout().block(Duration.ofSeconds(30))
        disconnectDisposable?.dispose()

        running = false
    }

    override fun isRunning(): Boolean = running

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(DiscordEventSubscriber::class.java)
    }
}
