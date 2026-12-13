package org.codecranachan.roster.test.discord

import com.github.tomakehurst.wiremock.client.WireMock.*
import org.codecranachan.roster.domain.discord.Snowflake

object DiscordApiStubs {

    fun stubForGetCurrentUserGuilds(json: String? = null) {
        stubFor(
            get(urlPathEqualTo("/users/@me/guilds")).willReturn(
                okJson(json ?: getMockData("get_current_user_guilds.json"))
            )
        )
    }

    fun stubForGetCurrentUserGuildMembership(guildId: Snowflake, json: String? = null) {
        stubFor(
            get(urlPathEqualTo("/users/@me/guilds/${guildId.id}/member")).willReturn(
                okJson(json ?: getMockData("get_current_user_guild_membership.json"))
            )
        )
    }

    private fun getMockData(file: String) =
        this::class.java.classLoader.getResource("wiremock/discord-api/$file")!!.readText()

}