package org.codecranachan.roster.domain.discord

import discord4j.rest.route.Routes
import org.codecranachan.roster.security.SecurityConfiguration.Companion.DISCORD_PROVIDER_ID
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType.APPLICATION_JSON_VALUE
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Component
class DiscordApiClient(
    authorizedClientManager: OAuth2AuthorizedClientManager,
    restClientBuilder: RestClient.Builder,
) {

    private val client = restClientBuilder
        .baseUrl(Routes.BASE_URL)
        .defaultHeader(HttpHeaders.ACCEPT, APPLICATION_JSON_VALUE)
        .requestInterceptor(
            OAuth2ClientHttpRequestInterceptor(authorizedClientManager).apply {
                setClientRegistrationIdResolver { DISCORD_PROVIDER_ID }
            }
        )
        .build()

    /**
     * Get the guilds the current user is a member of.
     *
     * [API Doc](https://docs.discord.com/developers/resources/user#get-current-user-guilds)
     */
    fun getCurrentUserGuilds(): List<UsersDiscordGuild> {
        val result = client
            .get()
            .uri(Routes.CURRENT_USER_GUILDS_GET.uriTemplate)
            .retrieve()
            .body<List<UsersDiscordGuild>>()
            ?: emptyList()

        return result
    }

    /**
     * Get the current user's roles in the given guild.
     *
     * [API Doc](https://docs.discord.com/developers/resources/user#get-current-user-guild-member)
     */
    fun getCurrentUserGuildRoles(guildId: Snowflake): UsersDiscordGuildMembership {
        val result = client
            .get()
            .uri(Routes.CURRENT_USER_GUILD_MEMBER_GET.uriTemplate, guildId.id)
            .retrieve()
            .body<UsersDiscordGuildMembership>()
            ?: UsersDiscordGuildMembership(emptyList())

        return result
    }
}

