package org.codecranachan.roster.domain.discord.bot

import discord4j.core.event.domain.guild.GuildDeleteEvent
import discord4j.core.event.domain.lifecycle.ReadyEvent
import discord4j.core.`object`.entity.User
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.discord.Snowflake
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class EventHandlerTestSetup : CrawlRosterTestSetup() {


    protected fun readyEvent(guilds: Set<ReadyEvent.Guild>): ReadyEvent {
        val user = mock<User>()
        whenever(user.username).thenReturn("TestBot")
        val event = mock<ReadyEvent>()
        whenever(event.self).thenReturn(user)
        whenever(event.guilds).thenReturn(guilds)
        return event
    }

    protected fun guildDeleteEvent(discordId: Snowflake, unavailable: Boolean): GuildDeleteEvent {
        val event = mock<GuildDeleteEvent>()
        whenever(event.guildId).thenReturn(discordId.toDiscordSnowflake())
        whenever(event.isUnavailable).thenReturn(unavailable)
        return event
    }

}