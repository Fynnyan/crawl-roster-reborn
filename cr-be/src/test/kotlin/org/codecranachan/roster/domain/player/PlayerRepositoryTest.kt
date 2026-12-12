package org.codecranachan.roster.domain.player

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDateTime
import java.time.ZoneOffset.UTC

class PlayerRepositoryTest : CrawlRosterTestSetup() {

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    private val now = LocalDateTime.of(2026, 12, 1, 8, 30).atOffset(UTC)

    @BeforeEach
    fun setUpClock() {
        adjustableInstantSource.setTo(now)
    }

    @AfterEach
    fun resetClock() {
        adjustableInstantSource.reset()
    }

    @Test
    fun `createPlayer persists the record and sets both audit timestamps`() {
        val record = newPlayerRecord()

        val created = playerRepository.createPlayer(record)

        assertThat(created.record.playerId).isEqualTo(record.playerId)
        assertThat(created.record.playerName).isEqualTo("Player")
        assertThat(created.record.discordId).isEqualTo("discordId".asSnowflake())
        assertThat(created.record.discordUsername).isEqualTo("username")
        assertThat(created.record.discordAvatarId).isEqualTo("avatar")
        assertThat(created.record.createdAt).isEqualTo(now)
        assertThat(created.record.updatedAt).isEqualTo(now)
    }

    @Test
    fun `updatePlayer updates player data and updated timestamp without changing created timestamp`() {
        val created = playerRepository.createPlayer(newPlayerRecord())
        val updatedAt = now.plusHours(1)
        adjustableInstantSource.setTo(updatedAt)

        val updated = playerRepository.updatePlayer(
            created.record.apply {
                playerName = "Updated Player"
                discordUsername = "updated-username"
                discordAvatarId = "updated-avatar"
            }
        )

        assertThat(updated.record.playerId).isEqualTo(created.playerId)
        assertThat(updated.record.playerName).isEqualTo("Updated Player")
        assertThat(updated.record.discordUsername).isEqualTo("updated-username")
        assertThat(updated.record.discordAvatarId).isEqualTo("updated-avatar")
        assertThat(updated.record.createdAt).isEqualTo(now)
        assertThat(updated.record.updatedAt).isEqualTo(updatedAt)
    }


    @Test
    fun `the lookups return null when no player matches`() {
        assertThat(playerRepository.getPlayerById(PlayerId.new())).isNull()
        assertThat(playerRepository.getPlayerByDiscordId("missing-discord-player".asSnowflake())).isNull()
    }

    private fun newPlayerRecord() = PlayerRecord().apply {
        this.playerId = PlayerId.new()
        this.playerName = "Player"
        this.discordId = "discordId".asSnowflake()
        this.discordUsername = "username"
        this.discordAvatarId = "avatar"
        this.spokenLanguages = emptyArray()
    }
}