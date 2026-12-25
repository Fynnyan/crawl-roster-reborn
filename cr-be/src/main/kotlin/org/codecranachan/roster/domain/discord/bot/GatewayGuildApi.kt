package org.codecranachan.roster.domain.discord.bot

import discord4j.core.GatewayDiscordClient
import discord4j.core.`object`.entity.channel.Category
import discord4j.rest.http.client.ClientException
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.discord.Snowflake.Companion.toDomainSnowflake
import org.codecranachan.roster.infrastrucutre.RosterException
import org.springframework.beans.factory.ObjectProvider
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

@Component
class GatewayGuildApi(
    private val gatewayClientProvider: ObjectProvider<GatewayDiscordClient>,
) {

    fun getGuildRoles(guildId: Snowflake): List<DiscordGuildRole> =
        gatewayClient()
            .getGuildRoles(guildId.toDiscordSnowflake())
            .map { DiscordGuildRole(it.id.toDomainSnowflake(), it.name) }
            .collectList()
            .mapDiscordErrors()
            .block()
            .orEmpty()

    fun getGuildChannelCategories(guildId: Snowflake): List<DiscordChannel> =
        gatewayClient()
            .getGuildChannels(guildId.toDiscordSnowflake())
            .filter { it is Category }
            .map { DiscordChannel(it.id.toDomainSnowflake(), it.name) }
            .collectList()
            .mapDiscordErrors()
            .block()
            .orEmpty()

    private fun gatewayClient(): GatewayDiscordClient = gatewayClientProvider.getIfAvailable()
        ?: throw RosterException(HttpStatus.SERVICE_UNAVAILABLE, "Discord bot is not enabled")

    private fun <T : Any> Mono<T>.mapDiscordErrors(): Mono<T> = this
        .onErrorMap(ClientException.isStatusCode(404)) {
            RosterException(HttpStatus.NOT_FOUND, "Discord guild was not found")
        }
        .onErrorMap(ClientException.isStatusCode(403)) {
            RosterException(HttpStatus.BAD_GATEWAY, "Bot is not a member of this Discord guild")
        }
        .onErrorMap(ClientException::class.java) {
            RosterException(HttpStatus.BAD_GATEWAY, "Unable to read guild data from Discord")
        }
}

data class DiscordGuildRole(
    val id: Snowflake,
    val name: String,
)

data class DiscordChannel(
    val id: Snowflake,
    val name: String,
)