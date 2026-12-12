package org.codecranachan.roster.domain.player

import org.codecranachan.roster.domain.discord.DiscordApiClient
import org.codecranachan.roster.domain.discord.Snowflake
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
    private val discordApiClient: DiscordApiClient,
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
        val usersGilds = discordApiClient.getCurrentUserGuilds().associateBy { it.id }
        val guilds = guildRepository.listGuilds()

        if (guilds.isNotEmpty()) {
            val memberships = guilds.map { guild ->
                val rolesForGuild = discordApiClient.getCurrentUserGuildRoles(guild.discordId)
                val matches = guild.findMatchingRoles(rolesForGuild.roles)

                GuildMembershipRecord().apply {
                    this.guildId = guild.guildId
                    this.playerId = playerId
                    this.isAdmin =
                        usersGilds[guild.discordId]?.isAdmin() == true ||
                        matches.any { it.appRole == AppRole.GUILD_ADMIN }
                    this.isGameMaster = matches.any { it.appRole == AppRole.GAME_MASTER }
                }
            }
            guildRepository.updateGuildMemberships(memberships)
            logger.info(
                LogMarkers.PLAYER,
                "Updated guild membership {} for player {}", memberships.map { it.guildId }, playerId
            )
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