package org.codecranachan.roster.security

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.player.PlayerRegistration
import org.codecranachan.roster.domain.player.PlayerService
import org.codecranachan.roster.security.DiscordOAuth2UserService.Companion.DISCORD_AVATAR_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2UserService.Companion.DISCORD_GLOBAL_NAME_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2UserService.Companion.DISCORD_ID_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2UserService.Companion.DISCORD_USERNAME_ATTRIBUTE
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.OAuth2AccessToken
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.security.oauth2.core.user.OAuth2User
import java.time.Instant

class DiscordOAuth2UserServiceTest : CrawlRosterTestSetup() {

    @Autowired
    private lateinit var playerService: PlayerService

    @Autowired
    private lateinit var registrations: ClientRegistrationRepository

    @Test
    fun `new Discord users are registered as players and returned as the principal`() {
        val discordId = "discord-12345"
        val user = discordUser(
            mapOf(
                DISCORD_ID_ATTRIBUTE to discordId,
                DISCORD_USERNAME_ATTRIBUTE to "discord-handle",
                DISCORD_GLOBAL_NAME_ATTRIBUTE to "Display Name",
                DISCORD_AVATAR_ATTRIBUTE to "avatar-hash",
            ),
        )

        val principal = callServiceWith(user).loadUser(userRequest())
        val player = playerService.getPlayerByDiscordId(discordId)

        assertThat(principal).isSameAs(user)
        assertThat(player).isNotNull
        assertThat(player!!.record.playerName).isEqualTo("Display Name")
        assertThat(player.record.discordId).isEqualTo(discordId)
        assertThat(player.record.discordHandle).isEqualTo("discord-handle")
        assertThat(player.record.discordAvatarId).isEqualTo("avatar-hash")
    }

    @Test
    fun `existing Discord users are not registered again`() {
        val discordId = "discord-12345"
        val user = discordUser(
            mapOf(
                DISCORD_ID_ATTRIBUTE to discordId,
                DISCORD_USERNAME_ATTRIBUTE to "returning"
            )
        )

        val existingPlayer = playerService.registerPlayer(
            PlayerRegistration("returning", discordId, "returning", null)
        )

        val resolvedPrincipal = callServiceWith(user).loadUser(userRequest())
        val player = playerService.getPlayerByDiscordId(discordId)!!

        assertThat(resolvedPrincipal).isSameAs(user)
        assertThat(player.record.playerId).isEqualTo(existingPlayer.record.playerId)
    }

    private fun callServiceWith(user: OAuth2User) =
        DiscordOAuth2UserService({ user }, playerService)

    private fun discordUser(attributes: Map<String, Any>) =
        DefaultOAuth2User(emptyList(), attributes, DISCORD_ID_ATTRIBUTE)

    private fun userRequest(): OAuth2UserRequest {
        val registration = requireNotNull(registrations.findByRegistrationId("discord"))
        val now = Instant.now()
        val accessToken = OAuth2AccessToken(
            OAuth2AccessToken.TokenType.BEARER,
            "test-token",
            now,
            now.plusSeconds(60),
        )
        return OAuth2UserRequest(registration, accessToken)
    }
}