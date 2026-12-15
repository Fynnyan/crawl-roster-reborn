package org.codecranachan.roster.test.discord.bot

import discord4j.core.GatewayDiscordClient
import discord4j.core.event.domain.Event
import org.codecranachan.roster.domain.discord.bot.DiscordEventListener
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.stereotype.Component
import reactor.core.publisher.Sinks

@Component
class GatewayDiscordClientTestFixture<E : Event>(discordEventListeners: List<DiscordEventListener<E>>) {
    val client: GatewayDiscordClient = mock()
    private val events = Sinks.many().multicast().onBackpressureBuffer<E>()

    init {
        discordEventListeners.forEach { listener ->
            whenever(client
                .on(listener.eventType))
                .thenReturn(events.asFlux())

            client
                .on(listener.eventType)
                .flatMap(listener::handleEvent)
                .onErrorResume(listener::handleError)
                .subscribe()
        }
    }

    fun emit(event: E) {
        events.emitNext(event, Sinks.EmitFailureHandler.FAIL_FAST)
    }
}