package org.codecranachan.roster.domain.discord.bot

import discord4j.common.util.Snowflake
import discord4j.core.event.domain.lifecycle.ReadyEvent
import discord4j.core.`object`.entity.User
import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ConnectionReadyEventTest : CrawlRosterTestSetup() {

    @Test
    fun `the event handler handles ready events with guilds`() {

        val guild = mock<ReadyEvent.Guild>()
        whenever(guild.id).thenReturn(Snowflake.of("100000000000000001"))

        withLogAppender(ConnectionReadyEvent::class.java) { appender ->

            discordMockClient.emit(mockReadyEvent(setOf(guild)))

            assertThat(appender.list.map { it.formattedMessage }).containsExactly(
                "Connected bot 'TestBot'",
                "Connected to guilds:\n guildId: 100000000000000001"
            )
        }
    }

    @Test
    fun `the event handler handles ready events without guilds`() {

        withLogAppender(ConnectionReadyEvent::class.java) { appender ->
            discordMockClient.emit(mockReadyEvent(emptySet()))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Connected bot 'TestBot'")
        }
    }

    private fun mockReadyEvent(guilds: Set<ReadyEvent.Guild>): ReadyEvent {
        val user = mock<User>()
        whenever(user.username).thenReturn("TestBot")
        val event = mock<ReadyEvent>()
        whenever(event.self).thenReturn(user)
        whenever(event.guilds).thenReturn(guilds)
        return event
    }


}