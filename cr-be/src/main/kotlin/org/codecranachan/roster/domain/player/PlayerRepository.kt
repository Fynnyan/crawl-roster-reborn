package org.codecranachan.roster.domain.player

import org.codecranachan.roster.infrastrucutre.RosterRepository
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.codecranachan.roster.jooq.tables.references.PLAYER
import org.jooq.DSLContext

@RosterRepository
class PlayerRepository(private val jooq: DSLContext) {

    fun createPlayer(newPlayer: PlayerRecord): PlayerModel {
        jooq.executeInsert(newPlayer)
        return getPlayerById(newPlayer.playerId!!)!!
    }

    fun getPlayerById(id: PlayerId): PlayerModel? {
        return jooq
            .selectFrom(PLAYER)
            .where(PLAYER.PLAYER_ID.eq(id))
            .fetchOne()
            ?.let { PlayerModel(it) }
    }

    fun getPlayerByDiscordId(discordId: String): PlayerModel? {
        return jooq
            .selectFrom(PLAYER)
            .where(PLAYER.DISCORD_ID.eq(discordId))
            .fetchOne()
            ?.let { PlayerModel(it) }
    }
}

