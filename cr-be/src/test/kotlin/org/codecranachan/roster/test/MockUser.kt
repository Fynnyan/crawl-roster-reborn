package org.codecranachan.roster.test

import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.domain.player.PlayerId
import org.codecranachan.roster.jooq.enums.Language
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.springframework.security.test.context.support.WithMockUser
import java.time.OffsetDateTime
import java.util.*

@WithMockUser
annotation class WithPlayerBlobbert {
    companion object {
        val playerId = PlayerId(UUID.fromString("01a2707d-ab1c-774c-953f-f582c17a5204"))
        const val discordUsername = ".blobbert"
        const val playerName = "Blobbert"
        const val roles = "ROLE_PLAYER"
        const val discordId = "100000000000000000"
        const val discordAvatarId = "1b0ec9f039ff47ff93ebd8bb4b732618"

        val record = PlayerRecord(
            playerId = playerId,
            playerName = playerName,
            discordId = discordId.asSnowflake(),
            discordUsername = discordUsername,
            discordAvatarId = discordAvatarId,
            spokenLanguages = arrayOf(Language.ENG, Language.DEU),
            createdAt = OffsetDateTime.parse("2026-01-01T00:00:00Z"),
            updatedAt = OffsetDateTime.parse("2026-01-01T00:00:00Z"),
        )
    }
}