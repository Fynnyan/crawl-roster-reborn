package org.codecranachan.roster.domain.player

import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.guild.GuildId
import org.codecranachan.roster.infrastrucutre.RosterRepository
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.codecranachan.roster.jooq.tables.references.GUILD_MEMBERSHIP
import org.codecranachan.roster.jooq.tables.references.PLAYER
import org.jooq.DSLContext
import java.time.Clock

@RosterRepository
class PlayerRepository(
    private val clock: Clock,
    private val jooq: DSLContext
) {

    fun createPlayer(newPlayer: PlayerRecord): PlayerModel {
        newPlayer.setCreated(clock)
        jooq.executeInsert(newPlayer)
        return getPlayerById(newPlayer.playerId!!)!!
    }

    fun updatePlayer(updated: PlayerRecord): PlayerModel {
        updated.setUpdated(clock)
        jooq.executeUpdate(updated)
        return getPlayerById(updated.playerId!!)!!
    }

    fun getPlayerById(id: PlayerId): PlayerModel? {
        return jooq
            .selectFrom(PLAYER)
            .where(PLAYER.PLAYER_ID.eq(id))
            .fetchOne()
            ?.let { PlayerModel(it) }
    }

    fun getPlayerByDiscordId(discordId: Snowflake): PlayerModel? {
        return jooq
            .selectFrom(PLAYER)
            .where(PLAYER.DISCORD_ID.eq(discordId))
            .fetchOne()
            ?.let { PlayerModel(it) }
    }

    fun getGuildMembership(playerId: PlayerId, guildId: GuildId): PlayerGuildMembership? {
        return jooq
            .selectFrom(GUILD_MEMBERSHIP)
            .where(GUILD_MEMBERSHIP.PLAYER_ID.eq(playerId))
            .and(GUILD_MEMBERSHIP.GUILD_ID.eq(guildId))
            .fetchOne { PlayerGuildMembership(playerId, it) }
    }
}

