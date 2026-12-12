package org.codecranachan.roster.domain.player

import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class PlayerService(
    private val playerRepository: PlayerRepository,
) {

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


    fun getPlayerByDiscordId(discordId: Snowflake): PlayerModel? {
        return playerRepository.getPlayerByDiscordId(discordId)
    }

    companion object {
        @JvmStatic
        val logger: Logger = LoggerFactory.getLogger(PlayerService::class.java)
    }
}