package org.codecranachan.roster.domain.discord.rest

import discord4j.rest.route.Routes
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.security.SecurityConfiguration.Companion.DISCORD_PROVIDER_ID
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType.APPLICATION_JSON_VALUE
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@ConfigurationProperties(prefix = "roster.discord.rest-api")
class DiscordRestClientConfiguration(
    /**
     * Base URL of the Discord REST API, reuse the provided url form the discord4j library
     * to be compatible, use the same api version as the library. Is used as reference.
     */
    val baseUrl: String = Routes.BASE_URL,
)

@Component
class DiscordApi(
    bearerTokenInterceptor: ClientHttpRequestInterceptor,
    restClientBuilder: RestClient.Builder,
    configuration: DiscordRestClientConfiguration,
) {

    private val client = restClientBuilder
        .baseUrl(configuration.baseUrl)
        .defaultHeader(HttpHeaders.ACCEPT, APPLICATION_JSON_VALUE)
        .requestInterceptor(bearerTokenInterceptor)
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

@Component
class DiscordBearerTokenInterceptor(
    private val authorizedClientManager: OAuth2AuthorizedClientManager
) {
    @Bean
    fun bearerTokenInterceptor(): ClientHttpRequestInterceptor {
        return OAuth2ClientHttpRequestInterceptor(authorizedClientManager).apply {
            setClientRegistrationIdResolver { DISCORD_PROVIDER_ID }
        }
    }
}