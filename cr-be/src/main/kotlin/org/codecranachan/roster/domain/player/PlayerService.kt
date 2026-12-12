package org.codecranachan.roster.domain.player

import org.codecranachan.roster.infrastrucutre.LogMarkers
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class PlayerService(private val playerRepository: PlayerRepository) {

    fun registerPlayer(newPlayer: PlayerRegistration): PlayerModel {
        logger.info(LogMarkers.PLAYER, "Registering new player {}", newPlayer.playerId)
        return playerRepository.createPlayer(newPlayer.toRecord())
    }

    fun getPlayerByDiscordId(discordId: String): PlayerModel? {
        return playerRepository.getPlayerByDiscordId(discordId)
    }

    companion object {
        @JvmStatic
        val logger: Logger = LoggerFactory.getLogger(PlayerService::class.java)
    }
}