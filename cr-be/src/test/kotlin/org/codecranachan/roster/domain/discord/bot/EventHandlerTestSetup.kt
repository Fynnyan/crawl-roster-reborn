package org.codecranachan.roster.domain.discord.bot

import discord4j.core.event.domain.guild.GuildCreateEvent
import discord4j.core.event.domain.guild.GuildDeleteEvent
import discord4j.core.event.domain.guild.GuildUpdateEvent
import discord4j.core.event.domain.lifecycle.ReadyEvent
import discord4j.core.`object`.entity.Guild
import discord4j.core.`object`.entity.User
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.discord.Snowflake
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

class EventHandlerTestSetup : CrawlRosterTestSetup() {


    protected fun readyEvent(guilds: Set<ReadyEvent.Guild>): ReadyEvent {
        val user: User = mock {
            on { username } doReturn "TestBot"
        }
        return mock {
            on { this.self } doReturn user
            on { this.guilds } doReturn guilds
        }
    }

    protected fun guildDeleteEvent(discordId: Snowflake, unavailable: Boolean): GuildDeleteEvent {
        return mock {
            on { guildId } doReturn discordId.toDiscordSnowflake()
            on { isUnavailable } doReturn unavailable
        }
    }

    protected fun guildCreateEvent(discordId: Snowflake, guildName: String): GuildCreateEvent {
        val discordGuild: Guild = mock {
            on { id } doReturn discordId.toDiscordSnowflake()
            on { name } doReturn guildName
        }
        return mock {
            on { guild } doReturn discordGuild
        }
    }

    protected fun guildUpdateEvent(discordId: Snowflake, guildName: String): GuildUpdateEvent {
        val discordGuild: Guild = mock {
            on { id } doReturn discordId.toDiscordSnowflake()
            on { name } doReturn guildName
        }
        return mock {
            on { current } doReturn discordGuild
        }
    }

}