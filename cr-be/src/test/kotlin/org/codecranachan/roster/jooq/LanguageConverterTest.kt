package org.codecranachan.roster.jooq

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.player.PlayerId
import org.codecranachan.roster.domain.player.PlayerRepository
import org.codecranachan.roster.jooq.enums.Language
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.springframework.beans.factory.annotation.Autowired

class LanguageConverterTest : CrawlRosterTestSetup() {

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    @Test
    fun `assert the force type conversion for the enum array works`() {

        val player = PlayerRecord().apply {
            playerId = PlayerId.new()
            playerName = "Test"
            spokenLanguages = arrayOf(Language.ENG, Language.DEU)
        }

        assertDoesNotThrow { playerRepository.createPlayer(player) }

        val inserted = playerRepository.getPlayerById(player.playerId!!)!!

        assertThat(inserted.record.spokenLanguages).containsExactlyInAnyOrder(*player.spokenLanguages!!)

    }
}