package org.codecranachan.roster.domain.player

import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.discord.rest.DiscordApi
import org.codecranachan.roster.domain.guild.GuildRepository
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.codecranachan.roster.jooq.enums.AppRole
import org.codecranachan.roster.jooq.tables.records.GuildMembershipRecord
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PlayerService(
    private val playerRepository: PlayerRepository,
    private val guildRepository: GuildRepository,
    private val discordApi: DiscordApi,
) {

    @Transactional
    fun syncPlayerData(user: DiscordUser): PlayerModel {

        val maybePlayer = getPlayerByDiscordId(user.discordId)

        val updatedPlayer: PlayerModel =
            if (maybePlayer == null) {
                val newPlayer = user.asNewPlayerRecord()
                logger.info(LogMarkers.PLAYER, "Registering new player {}", newPlayer.playerId)
                playerRepository.createPlayer(newPlayer)
            } else {
                val updated: PlayerRecord = maybePlayer.record.apply {
                    playerName = user.playerName
                    // Discords username can be changed by the user, so we need to update it
                    discordUsername = user.discordUsername
                    discordAvatarId = user.discordAvatarId
                }
                logger.info(LogMarkers.PLAYER, "Updating existing player {}", updated.playerId)
                playerRepository.updatePlayer(updated)
            }

        return updatedPlayer
    }

    fun syncGuildMembership(playerId: PlayerId) {
        val usersGilds = discordApi.getCurrentUserGuilds().associateBy { it.id }

        if (usersGilds.isEmpty()) {
            logger.info(LogMarkers.PLAYER, "Player {} has not joined any discord guilds.", playerId)
            return
        }

        val availableGuilds = guildRepository.listGuilds()
        val joinedGuilds = availableGuilds.filter { usersGilds.containsKey(it.discordId) }
        val memberships = joinedGuilds.map { guild ->

            val rolesForGuild = discordApi.getCurrentUserGuildRoles(guild.discordId)
            val roleMatches = guild.findMatchingRoles(rolesForGuild.roles)

            GuildMembershipRecord().apply {
                this.guildId = guild.guildId
                this.playerId = playerId
                this.isAdmin =
                    usersGilds[guild.discordId]?.isAdmin() == true ||
                    roleMatches.any { it.appRole == AppRole.GUILD_ADMIN }
                this.isGameMaster = roleMatches.any { it.appRole == AppRole.GAME_MASTER }
            }
        }
        if (memberships.isNotEmpty()) {
            guildRepository.updateGuildMemberships(memberships)
            logger.info(
                LogMarkers.PLAYER,
                "Updated guild membership {} for player {}", memberships.map { it.guildId }, playerId
            )
        } else {
            logger.info(LogMarkers.PLAYER, "No membership updates for player {}", playerId)
        }
    }


    fun getPlayerByDiscordId(discordId: Snowflake): PlayerModel? {
        return playerRepository.getPlayerByDiscordId(discordId)
    }

    companion object {
        @JvmStatic
        val logger: Logger = LoggerFactory.getLogger(PlayerService::class.java)
    }
}