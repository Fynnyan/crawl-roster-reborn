package org.codecranachan.roster.jooq

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.domain.player.PlayerId
import org.codecranachan.roster.jooq.enums.Language
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.codecranachan.roster.jooq.tables.references.PLAYER
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

class LanguageConverterTest : CrawlRosterTestSetup() {

    @Test
    fun `assert the force type conversion for the enum array works`() {

        val player = PlayerRecord().apply {
            playerId = PlayerId.new()
            playerName = "Test"
            spokenLanguages = arrayOf(Language.ENG, Language.DEU)
        }

        assertDoesNotThrow { jooq.executeInsert(player) }

        val inserted = jooq.selectFrom(PLAYER)
            .where(PLAYER.PLAYER_ID.eq(player.playerId))
            .fetchOne()

        assertThat(inserted?.spokenLanguages).containsExactlyInAnyOrder(*player.spokenLanguages!!)

    }
}