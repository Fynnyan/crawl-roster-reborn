package org.codecranachan.roster.test.discord.bot

import discord4j.core.GatewayDiscordClient
import discord4j.core.event.domain.Event
import jakarta.annotation.PreDestroy
import org.codecranachan.roster.domain.discord.bot.DiscordEventListener
import org.codecranachan.roster.domain.discord.bot.DiscordEventSubscriber
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono
import reactor.core.publisher.Sinks

/**
 * Mocked [GatewayDiscordClient] for the tests of the event handlers,
 * so the tests do the real subscription and error handling.
 * Use [emit] to publish Discord events.
 */
@Component
class MockDiscordGatewayClient(discordEventListeners: List<DiscordEventListener<*>>) {

    private val events = Sinks.many().multicast().onBackpressureBuffer<Event>()

    private val client: GatewayDiscordClient = mock {
        on { on(any<Class<Event>>()) }.thenAnswer { invocation ->
            // like the real gateway, only deliver events of the requested type
            events.asFlux().ofType(invocation.getArgument<Class<Event>>(0))
        }
        on { onDisconnect() }.thenReturn(Mono.never())
        on { logout() }.thenReturn(Mono.empty())
    }

    private val subscriptions = DiscordEventSubscriber(client, discordEventListeners).apply { start() }

    fun emit(event: Event) {
        events.emitNext(event, Sinks.EmitFailureHandler.FAIL_FAST)
    }

    @PreDestroy
    fun stop() {
        subscriptions.stop()
    }
}
