package org.codecranachan.roster.test

import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.domain.player.PlayerId
import org.codecranachan.roster.jooq.enums.Language
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.codecranachan.roster.test.WithPlayerBlobbert.Companion.DISCORD_ID
import org.codecranachan.roster.test.WithPlayerBlobbert.Companion.ROLE
import org.springframework.security.test.context.support.WithMockUser
import java.time.OffsetDateTime
import java.util.*

@WithMockUser(username = DISCORD_ID, roles = [ROLE])
annotation class WithPlayerBlobbert {
    companion object {
        val PLAYER_ID = PlayerId(UUID.fromString("01a2707d-ab1c-774c-953f-f582c17a5204"))
        const val DISCORD_USERNAME = ".blobbert"
        const val PLAYER_NAME = "Blobbert"
        const val ROLE = "PLAYER"
        const val DISCORD_ID = "100000000000000000"
        const val DISCORD_AVATAR_ID = "1b0ec9f039ff47ff93ebd8bb4b732618"

        val record = PlayerRecord(
            playerId = PLAYER_ID,
            playerName = PLAYER_NAME,
            discordId = DISCORD_ID.asSnowflake(),
            discordUsername = DISCORD_USERNAME,
            discordAvatarId = DISCORD_AVATAR_ID,
            spokenLanguages = arrayOf(Language.ENG, Language.DEU),
            createdAt = OffsetDateTime.parse("2026-01-01T00:00:00Z"),
            updatedAt = OffsetDateTime.parse("2026-01-01T00:00:00Z"),
        )
    }
}