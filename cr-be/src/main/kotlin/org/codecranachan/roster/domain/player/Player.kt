package org.codecranachan.roster.domain.player

import org.codecranachan.roster.domain.Id
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.newUUID7
import org.codecranachan.roster.jooq.tables.records.GuildMembershipRecord
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import java.util.*

@JvmInline
value class PlayerId(override val id: UUID) : Id {
    companion object {
        fun new(): PlayerId = PlayerId(newUUID7())
    }
}

data class PlayerModel(
    val record: PlayerRecord
) {
    val playerId = record.playerId!!
}

data class PlayerGuildMembership(
    val playerId: PlayerId,
    private val membership: GuildMembershipRecord
) {
    val guildId = membership.guildId!!
    val isAdmin = membership.isAdmin!!
    val isGameMaster = membership.isGameMaster!!
}

data class DiscordUser(
    val discordId: Snowflake,
    /**
     * Discord user’s username, not unique across the discord platform
     * Used to identify the player, used in mentions
     */
    val discordUsername: String,
    /**
     * Discord display name
     */
    val discordHandle: String?,
    val discordAvatarId: String?,
) {
    val playerName: String = discordHandle ?: discordUsername

    fun asNewPlayerRecord() = PlayerRecord(
        playerId = PlayerId.new(),
        playerName = playerName,
        discordUsername = discordUsername,
        discordId = discordId,
        discordAvatarId = discordAvatarId,
        spokenLanguages = emptyArray()
    )
}