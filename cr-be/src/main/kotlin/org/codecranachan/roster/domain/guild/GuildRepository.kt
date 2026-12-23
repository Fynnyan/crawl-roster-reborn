package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.RosterRepository
import org.codecranachan.roster.jooq.tables.records.GuildMembershipRecord
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.codecranachan.roster.jooq.tables.records.GuildRoleMappingRecord
import org.codecranachan.roster.jooq.tables.references.GUILD
import org.codecranachan.roster.jooq.tables.references.GUILD_MEMBERSHIP
import org.codecranachan.roster.jooq.tables.references.GUILD_ROLE_MAPPING
import org.jooq.DSLContext
import org.jooq.impl.DSL.excluded
import java.time.Clock
import java.time.OffsetDateTime

@RosterRepository
class GuildRepository(
    private val jooq: DSLContext,
    private val clock: Clock,
) {

    fun addGuild(guild: GuildRecord): GuildModel {
        guild.setCreated(clock)
        jooq.executeInsert(guild)
        return findGuild(guild.guildId!!)!!
    }

    fun findGuild(guildId: GuildId): GuildModel? {
        return findGuildStatement(guildId).firstOrNull()
    }

    fun listGuilds(): List<GuildModel> {
        return findGuildStatement()
    }

    private fun findGuildStatement(guildId: GuildId? = null): List<GuildModel> {
        return jooq
            .select(GUILD.asterisk(), GUILD_ROLE_MAPPING.asterisk())
            .from(GUILD)
            .leftJoin(GUILD_ROLE_MAPPING).on(GUILD_ROLE_MAPPING.GUILD_ID.eq(GUILD.GUILD_ID))
            .let {
                if (guildId != null) it.where(GUILD.GUILD_ID.eq(guildId))
                else it
            }
            .fetch()
            .intoGroups(GUILD, GUILD_ROLE_MAPPING)
            .map { (guild, roleMappings) ->
                GuildModel(
                    guild,
                    // the grouping produces an empty record if not role mappings exist
                    roleMappings.mapNotNull { if (it.mappingId != null) GuildRoleMapping(it) else null }
                )
            }
    }

    fun findGuildByDiscordId(discordId: Snowflake): GuildModel? {
        return jooq
            .select(GUILD.asterisk(), GUILD_ROLE_MAPPING.asterisk())
            .from(GUILD)
            .leftJoin(GUILD_ROLE_MAPPING).on(GUILD_ROLE_MAPPING.GUILD_ID.eq(GUILD.GUILD_ID))
            .where(GUILD.DISCORD_ID.eq(discordId))
            .fetch()
            .intoGroups(GUILD, GUILD_ROLE_MAPPING)
            .map { (guild, roleMappings) ->
                GuildModel(
                    guild,
                    // the grouping produces an empty record if not role mappings exist
                    roleMappings.mapNotNull { if (it.mappingId != null) GuildRoleMapping(it) else null })
            }
            .firstOrNull()
    }

    fun addGuildRoleMappings(roles: List<GuildRoleMappingRecord>) {
        roles.forEach { it.setCreated(clock) }
        jooq.batchInsert(roles).execute()
    }

    fun updateGuildMemberships(memberships: List<GuildMembershipRecord>) {
        memberships.forEach { it.setCreated(clock) }
        jooq.insertInto(GUILD_MEMBERSHIP)
            .set(memberships)
            .onDuplicateKeyUpdate()
            .set(GUILD_MEMBERSHIP.IS_ADMIN, excluded(GUILD_MEMBERSHIP.IS_ADMIN))
            .set(GUILD_MEMBERSHIP.IS_GAME_MASTER, excluded(GUILD_MEMBERSHIP.IS_GAME_MASTER))
            .set(GUILD_MEMBERSHIP.UPDATED_AT, excluded(GUILD_MEMBERSHIP.UPDATED_AT))
            .execute()
    }

    fun updateGuild(discordId: Snowflake, guild: GuildRecord): GuildId? {
        return jooq.update(GUILD)
            .set(GUILD.NAME, guild.name)
            .set(GUILD.UPDATED_AT, OffsetDateTime.now(clock))
            .where(GUILD.DISCORD_ID.eq(discordId))
            .returning(GUILD.GUILD_ID)
            .fetchOne { it.guildId }
    }

    fun unlinkGuild(discordId: Snowflake): GuildId? {
        return updateGuildLink(discordId, false)
    }

    fun linkGuild(discordId: Snowflake): GuildId? {
        return updateGuildLink(discordId, true)
    }

    fun updateGuildLink(discordId: Snowflake, linked: Boolean): GuildId? {
        return jooq.update(GUILD)
            .set(GUILD.LINKED, linked)
            .set(GUILD.UPDATED_AT, OffsetDateTime.now(clock))
            .where(GUILD.DISCORD_ID.eq(discordId))
            .returning(GUILD.GUILD_ID)
            .fetchOne { it.guildId }
    }
}