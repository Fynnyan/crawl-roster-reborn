package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.domain.discord.DiscordGuild
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class GuildService(
    private val guildRepository: GuildRepository,
) {

    fun findGuildByDiscordId(discordId: Snowflake): GuildModel? {
        return guildRepository.findGuildByDiscordId(discordId)
    }

    fun createGuild(discordGuild: DiscordGuild): GuildModel {
        val newGuild = guildRepository.addGuild(
            GuildRecord().apply {
                guildId = GuildId.new()
                name = discordGuild.name
                discordId = discordGuild.discordId
                linked = true
            }
        )
        logger.info("Created new guild {} with from discord", newGuild.guildId)
        return newGuild
    }

    fun linkGuild(discordId: Snowflake) {
        val guildId = guildRepository.linkGuild(discordId)
        if (guildId != null) logger.info("Linked guild {} with discordId {}", guildId, discordId)
        else logger.info("Guild with discordId {} does not exits.", discordId)
    }

    fun unlinkGuild(discordId: Snowflake) {
        val guildId = guildRepository.unlinkGuild(discordId)
        if (guildId != null) logger.info("Unlinked guild {} with discordId {}", guildId, discordId)
        else logger.info("Guild with discordId {} does not exits.", discordId)
    }

    fun updateGuild(update: DiscordGuild) {
        val guildId = guildRepository.updateGuild(
            update.discordId,
            GuildRecord().apply {
                name = update.name
            }
        )
        if (guildId != null) logger.info("Update guild {} with discord data", guildId)
        else logger.info("Guild with discordId {} does not exits.", update.discordId)
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(GuildService::class.java)
    }

}