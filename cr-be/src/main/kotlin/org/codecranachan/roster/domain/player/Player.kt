package org.codecranachan.roster.domain.player

import org.codecranachan.roster.domain.Id
import org.codecranachan.roster.infrastrucutre.newUUID7
import org.codecranachan.roster.jooq.enums.Language
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import java.util.*

data class PlayerModel(
    val record: PlayerRecord
)

@JvmInline
value class PlayerId(override val id: UUID) : Id {
    companion object {
        fun new(): PlayerId = PlayerId(newUUID7())
    }
}

data class PlayerRegistration(
    val playerName: String,
    val discordId: String?,
    val discordHandle: String?,
    val discordAvatarId: String?,
) {
    val playerId: PlayerId = PlayerId.new()
    val spokenLanguages: List<Language> = emptyList()

    fun toRecord() = PlayerRecord(
        playerId = playerId,
        playerName = playerName,
        discordId = discordId,
        discordHandle = discordHandle,
        discordAvatarId = discordAvatarId,
        spokenLanguages = spokenLanguages.toTypedArray()
    )
}