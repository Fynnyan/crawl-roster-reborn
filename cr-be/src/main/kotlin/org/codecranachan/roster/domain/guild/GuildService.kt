package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.domain.discord.Snowflake
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class GuildService(
    private val guildRepository: GuildRepository,
) {

    fun unlinkGuild(discordId: Snowflake) {
        val result = guildRepository.unlinkGuild(discordId)
        if (result != null) logger.info("Unlinked guild {} with discordId {}", result, discordId)
        else logger.info("Guild with discordId {} does not exits.", discordId)
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(GuildService::class.java)
    }

}