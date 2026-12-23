package org.codecranachan.roster.domain.discord.bot

import discord4j.common.util.Snowflake
import discord4j.core.event.domain.lifecycle.ReadyEvent
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ConnectionReadyEventTest : EventHandlerTestSetup() {

    @Test
    fun `the event handler handles ready events with guilds`() {

        val guild = mock<ReadyEvent.Guild>()
        whenever(guild.id).thenReturn(Snowflake.of("100000000000000001"))

        withLogAppender(ConnectionReadyEvent::class.java) { appender ->

            discordMockClient.emit(readyEvent(setOf(guild)))

            assertThat(appender.list.map { it.formattedMessage }).containsExactly(
                "Connected bot 'TestBot'",
                "Connected to guilds:\n guildId: 100000000000000001"
            )
        }
    }

    @Test
    fun `the event handler handles ready events without guilds`() {

        withLogAppender(ConnectionReadyEvent::class.java) { appender ->
            discordMockClient.emit(readyEvent(emptySet()))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Connected bot 'TestBot'")
        }
    }




}