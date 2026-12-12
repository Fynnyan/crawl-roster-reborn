package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.domain.Id
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.newUUID7
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.codecranachan.roster.jooq.tables.records.GuildRoleMappingRecord
import java.util.*


data class GuildModel(
    val guildRecord: GuildRecord,
    val roleMappingRecords: List<GuildRoleMappingRecord>
) {

    val guildId: GuildId = guildRecord.guildId!!
    val discordId: Snowflake = guildRecord.discordId!!

    fun findMatchingRoles(roleIds: List<Snowflake>): List<GuildRoleMappingRecord> {
        return roleMappingRecords.filter { it.externalRoleId in roleIds }
    }
}

@JvmInline
value class GuildId(override val id: UUID) : Id {
    companion object {
        fun new(): GuildId = GuildId(newUUID7())
    }
}
