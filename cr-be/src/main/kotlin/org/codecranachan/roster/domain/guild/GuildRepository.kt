package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.RosterRepository
import org.codecranachan.roster.jooq.tables.references.GUILD
import org.codecranachan.roster.jooq.tables.references.GUILD_ROLE_MAPPING
import org.jooq.DSLContext

@RosterRepository
class GuildRepository(
    private val jooq: DSLContext
) {

    fun findGuildsBy(discordIds: List<Snowflake>): List<GuildModel> {
        return jooq
            .select(GUILD.asterisk(), GUILD_ROLE_MAPPING.asterisk())
            .from(GUILD)
            .leftJoin(GUILD_ROLE_MAPPING).on(GUILD_ROLE_MAPPING.GUILD_ID.eq(GUILD.GUILD_ID))
            .where(GUILD.DISCORD_ID.`in`(discordIds))
            .fetch()
            .intoGroups(GUILD, GUILD_ROLE_MAPPING)
            .map { GuildModel(it.key, it.value.toList()) }
    }
}