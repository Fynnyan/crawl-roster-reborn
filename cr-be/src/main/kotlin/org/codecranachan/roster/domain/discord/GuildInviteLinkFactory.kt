package org.codecranachan.roster.domain.discord

import org.codecranachan.roster.CrawlRosterConfiguration
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder
import java.net.URI

@Component
class GuildInviteLinkFactory(
    private val configuration: CrawlRosterConfiguration,
) {
    fun create(discordGuildId: Snowflake): URI =
        UriComponentsBuilder.fromUriString(configuration.discord.authorizeUrl)
            .queryParam("client_id", configuration.discord.clientId)
            .queryParam("scope", "bot")
            .queryParam("permissions", configuration.discord.botPermissionValue)
            // scope the invite link to the selected guild
            .queryParam("guild_id", discordGuildId.id)
            .queryParam("disable_guild_select", "true")
            .build()
            .encode()
            .toUri()
}