package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.infrastrucutre.RosterRepository
import org.codecranachan.roster.jooq.tables.records.GuildMembershipRecord
import org.codecranachan.roster.jooq.tables.references.GUILD
import org.codecranachan.roster.jooq.tables.references.GUILD_MEMBERSHIP
import org.codecranachan.roster.jooq.tables.references.GUILD_ROLE_MAPPING
import org.jooq.DSLContext
import org.jooq.impl.DSL.excluded
import java.time.Clock

@RosterRepository
class GuildRepository(
    private val jooq: DSLContext,
    private val clock: Clock,
) {

    fun listGuilds(): List<GuildModel> {
        return jooq
            .select(GUILD.asterisk(), GUILD_ROLE_MAPPING.asterisk())
            .from(GUILD)
            .leftJoin(GUILD_ROLE_MAPPING).on(GUILD_ROLE_MAPPING.GUILD_ID.eq(GUILD.GUILD_ID))
            .fetch()
            .intoGroups(GUILD, GUILD_ROLE_MAPPING)
            .map { GuildModel(it.key, it.value.toList()) }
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

}