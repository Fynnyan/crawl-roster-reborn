package org.codecranachan.roster.domain.discord.rest

import com.github.tomakehurst.wiremock.client.WireMock
import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.test.WithPlayerBlobbert
import org.codecranachan.roster.test.discord.DiscordApiStubs
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders

class DiscordAPIClientTest(
    @Autowired
    private val discordApi: DiscordApi
) : CrawlRosterTestSetup() {

    @Test
    @WithPlayerBlobbert
    fun `verify the discord api client setup and verify the usage of the interceptor`() {
        val guildId = "100000000000000000".asSnowflake()

        DiscordApiStubs.stubForGetCurrentUserGuilds()
        DiscordApiStubs.stubForGetCurrentUserGuildMembership(guildId)

        val guilds = discordApi.getCurrentUserGuilds()
        val membership = discordApi.getCurrentUserGuildRoles(guildId)

        assertThat(guilds.map { it.name }).containsExactly(
            "Guild where user is member",
            "Guild where user is owner",
            "Guild where user is admin",
        )
        assertThat(membership.roles.map { it.id }).containsExactly("100000000000000000")

        verifyRequest("/users/@me/guilds", "token-${WithPlayerBlobbert.DISCORD_ID}")
        verifyRequest("/users/@me/guilds/${guildId.id}/member", "token-${WithPlayerBlobbert.DISCORD_ID}")
    }

    private fun verifyRequest(path: String, token: String) {
        WireMock.verify(
            1,
            WireMock.getRequestedFor(WireMock.urlPathEqualTo(path))
                .withHeader(
                    HttpHeaders.AUTHORIZATION,
                    WireMock.equalTo("Bearer $token")
                ),
        )
    }
}