package org.codecranachan.roster.security

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.domain.player.DiscordUser
import org.codecranachan.roster.domain.player.PlayerService
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_AVATAR_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_GLOBAL_NAME_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_ID_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_USERNAME_ATTRIBUTE
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.OAuth2AccessToken
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.security.oauth2.core.user.OAuth2User
import java.time.Instant
import java.time.InstantSource
import java.time.LocalDateTime
import java.time.ZoneOffset.UTC

class DiscordOAuth2UserServiceTest : CrawlRosterTestSetup() {

    @Autowired
    private lateinit var instantSource: InstantSource

    @Autowired
    private lateinit var playerService: PlayerService

    @BeforeEach
    fun setup() {
        adjustableInstantSource.setTo(now)
    }

    @AfterEach
    fun cleanup() {
        adjustableInstantSource.reset()
    }

    val now = LocalDateTime
        .of(2026, 12, 1, 8, 30)
        .atOffset(UTC)

    @Test
    fun `new Discord users are registered as players and returned as the principal`() {
        val discordId = "discord-12345".asSnowflake()
        val user = resolvedOAuthUser(
            mapOf(
                DISCORD_ID_ATTRIBUTE to discordId.id,
                DISCORD_USERNAME_ATTRIBUTE to "discord-username",
                DISCORD_GLOBAL_NAME_ATTRIBUTE to "Display Name",
                DISCORD_AVATAR_ATTRIBUTE to "avatar-hash",
            ),
        )

        val principal = callServiceWith(user).loadUser(userRequest())
        val player = playerService.getPlayerByDiscordId(discordId)

        assertThat(principal).isEqualTo(
            DiscordOAuth2User(
                DiscordUser(
                    discordId,
                    "discord-username",
                    "Display Name",
                    "avatar-hash",
                )
            )
        )
        assertThat(player).isNotNull
        assertThat(player!!.record.playerName).isEqualTo("Display Name")
        assertThat(player.record.discordId).isEqualTo(discordId)
        assertThat(player.record.discordUsername).isEqualTo("discord-username")
        assertThat(player.record.discordAvatarId).isEqualTo("avatar-hash")
        assertThat(player.record.createdAt).isEqualTo(now)
        assertThat(player.record.updatedAt).isEqualTo(now)
    }

    @Test
    fun `existing Discord users are not registered again`() {
        val discordId = "discord-12345".asSnowflake()
        val user = resolvedOAuthUser(
            mapOf(
                DISCORD_ID_ATTRIBUTE to discordId.id,
                DISCORD_USERNAME_ATTRIBUTE to "returning",
                DISCORD_GLOBAL_NAME_ATTRIBUTE to "Updated",
                DISCORD_AVATAR_ATTRIBUTE to "12345",
            )
        )

        val existingPlayer = playerService.syncPlayerData(
            DiscordUser(discordId, "returning", "returning", null)
        )

        val later = now.plusHours(1)
        adjustableInstantSource.setTo(later)

        val resolvedPrincipal = callServiceWith(user).loadUser(userRequest())
        val player = playerService.getPlayerByDiscordId(discordId)!!

        assertThat(resolvedPrincipal).isEqualTo(
            DiscordOAuth2User(
                DiscordUser(
                    discordId,
                    "returning",
                    "Updated",
                    "12345",
                )
            )
        )
        assertThat(player.record.playerId).isEqualTo(existingPlayer.record.playerId)
        assertThat(player.record.playerName).isEqualTo("Updated")
        assertThat(player.record.discordId).isEqualTo(discordId)
        assertThat(player.record.discordUsername).isEqualTo("returning")
        assertThat(player.record.discordAvatarId).isEqualTo("12345")
        assertThat(player.record.createdAt).isEqualTo(now)
        assertThat(player.record.updatedAt).isEqualTo(later)
    }

    private fun callServiceWith(user: OAuth2User) =
        DiscordOAuth2UserService({ user })

    private fun resolvedOAuthUser(attributes: Map<String, Any>) =
        DefaultOAuth2User(listOf(SimpleGrantedAuthority("BOB")), attributes, DISCORD_ID_ATTRIBUTE)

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