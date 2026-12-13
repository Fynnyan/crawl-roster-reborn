package org.codecranachan.roster.domain.player

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.discord.DiscordApi
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.domain.guild.GuildId
import org.codecranachan.roster.domain.guild.GuildModel
import org.codecranachan.roster.domain.guild.GuildRepository
import org.codecranachan.roster.jooq.enums.AppRole
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.codecranachan.roster.jooq.tables.records.GuildRoleMappingRecord
import org.codecranachan.roster.test.WithPlayerBlobbert
import org.codecranachan.roster.test.discord.DiscordApiStubs
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import java.time.LocalDateTime
import java.time.ZoneOffset.UTC

class PlayerServiceTest : CrawlRosterTestSetup() {

    @Autowired
    private lateinit var playerService: PlayerService

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    @MockitoSpyBean
    private lateinit var guildRepository: GuildRepository

    @MockitoSpyBean
    private lateinit var discordApi: DiscordApi

    private val now = LocalDateTime.of(2026, 12, 1, 8, 30).atOffset(UTC)

    @BeforeEach
    fun setUpClock() {
        adjustableInstantSource.setTo(now)
    }

    @AfterEach
    fun cleanUp() {
        adjustableInstantSource.reset()
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `syncPlayerData registers a new player`() {
        val user = DiscordUser(
            Snowflake.new(),
            "username",
            "Name",
            "avatar-id",
        )

        val player = playerService.syncPlayerData(user)

        assertThat(player.record.playerName).isEqualTo("Name")
        assertThat(player.record.discordId).isEqualTo(user.discordId)
        assertThat(player.record.discordUsername).isEqualTo("username")
        assertThat(player.record.discordAvatarId).isEqualTo("avatar-id")
        assertThat(player.record.createdAt).isEqualTo(now)
        assertThat(player.record.updatedAt).isEqualTo(now)
    }

    @Test
    fun `syncPlayerData updates an existing player`() {
        val discordId = Snowflake.new()
        val original = playerService.syncPlayerData(DiscordUser(discordId, "old-username", "Old Name", "old-avatar"))
        val updatedAt = now.plusHours(1)
        adjustableInstantSource.setTo(updatedAt)

        val updated = playerService.syncPlayerData(DiscordUser(discordId, "new-username", null, null))

        assertThat(updated.playerId).isEqualTo(original.playerId)
        assertThat(updated.record.playerName)
            .`as`("Will set the username if the discord handle is not set")
            .isEqualTo("new-username")
        assertThat(updated.record.discordUsername).isEqualTo("new-username")
        assertThat(updated.record.discordAvatarId).isNull()
        assertThat(updated.record.createdAt).isEqualTo(now)
        assertThat(updated.record.updatedAt).isEqualTo(updatedAt)
    }

    @Test
    fun `syncGuildMembership derives admin and game master status from guild permissions and mapped roles and updates memberships`() {
        val adminByPermission = setupGuild("Permission Admin", AppRole.GUILD_ADMIN, "role-unused")
        val adminByRole = setupGuild("Role Admin", AppRole.GUILD_ADMIN, "role-admin")
        val gameMaster = setupGuild("Game Master", AppRole.GAME_MASTER, "role-game-master")
        val playerId = WithPlayerBlobbert.record.playerId!!
        val guilds = listOf(adminByPermission, adminByRole, gameMaster)

        DiscordApiStubs.stubForGetCurrentUserGuilds(
            """
            [
              { "id": "${adminByPermission.discordId.id}", "name":"Permission Admin", "owner":false, "permissions": 8 },
              { "id": "${adminByRole.discordId.id}", "name":"Role Admin", "owner":false, "permissions": 0 },
              { "id": "${gameMaster.discordId.id}", "name":"Game Master", "owner":false, "permissions": 0 }
            ]            
            """.trimIndent()
        )

        DiscordApiStubs.stubForGetCurrentUserGuildMembership(
            adminByPermission.discordId,
            """{ "roles" : [ "other-role" ] }""".trimIndent()
        )
        DiscordApiStubs.stubForGetCurrentUserGuildMembership(
            adminByRole.discordId,
            """{ "roles" : [ "role-admin" ] }""".trimIndent()
        )
        DiscordApiStubs.stubForGetCurrentUserGuildMembership(
            gameMaster.discordId,
            """{ "roles" : [ "role-game-master" ] }""".trimIndent()
        )

        playerService.syncGuildMembership(playerId)

        assertMembership(playerId, adminByPermission.guildId, isAdmin = true, isGameMaster = false)
        assertMembership(playerId, adminByRole.guildId, isAdmin = true, isGameMaster = false)
        assertMembership(playerId, gameMaster.guildId, isAdmin = false, isGameMaster = true)

        // sync for existing roles - updates the player's memberships

        val updatedAt = now.plusHours(1)
        adjustableInstantSource.setTo(updatedAt)

        DiscordApiStubs.stubForGetCurrentUserGuilds(
            """
            [
              { "id": "${adminByPermission.discordId.id}", "name":"Permission Admin", "owner":false, "permissions": 0 },
              { "id": "${adminByRole.discordId.id}", "name":"Role Admin", "owner":false, "permissions": 0 },
              { "id": "${gameMaster.discordId.id}", "name":"Game Master", "owner":false, "permissions": 0 }
            ]            
            """.trimIndent()
        )

        guilds.forEach { DiscordApiStubs.stubForGetCurrentUserGuildMembership(it.discordId, """{ "roles":[] }""") }

        playerService.syncGuildMembership(playerId)

        guilds.forEach { assertMembership(playerId, it.guildId, isAdmin = false, isGameMaster = false) }
    }

    @Test
    @WithMockUser
    fun `syncGuildMembership returns early when the player has not joined any discord guilds`() {

        DiscordApiStubs.stubForGetCurrentUserGuilds("[]")

        playerService.syncGuildMembership(PlayerId.new())

        verify(discordApi).getCurrentUserGuilds()
        verify(guildRepository, never()).updateGuildMemberships(any())
    }

    @Test
    fun `syncGuildMembership skips the operation if the user is not part of any linked guild`() {

        DiscordApiStubs.stubForGetCurrentUserGuilds(
            //language=json
            """
            [{
                "id": "900000000000000000",
                "name": "Some Guild",
                "owner": false,
                "permissions": "0",
                "features": []
            }]
            """.trimIndent())

        playerService.syncGuildMembership(PlayerId.new())

        verify(discordApi).getCurrentUserGuilds()
        verify(guildRepository, never()).updateGuildMemberships(any())
    }

    private fun setupGuild(name: String, role: AppRole, roleId: String): GuildModel {
        val guild = guildRepository.addGuild(
            GuildRecord().apply {
                this.guildId = GuildId.new()
                this.name = name
                this.discordId = Snowflake.new()
            }
        )

        val roles = listOf(GuildRoleMappingRecord().apply {
            guildId = guild.guildId
            appRole = role
            externalRoleName = "$name role"
            externalRoleId = roleId.asSnowflake()
        })

        guildRepository.addGuildRoleMappings(roles)

        return guild.copy(roleMappingRecords = roles)
    }

    private fun assertMembership(playerId: PlayerId, guildId: GuildId, isAdmin: Boolean, isGameMaster: Boolean) {
        val membership = playerRepository.getGuildMembership(playerId, guildId)!!
        assertThat(membership.isAdmin).isEqualTo(isAdmin)
        assertThat(membership.isGameMaster).isEqualTo(isGameMaster)
    }

}