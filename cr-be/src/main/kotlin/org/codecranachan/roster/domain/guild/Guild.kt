package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.domain.Id
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.newUUID7
import org.codecranachan.roster.jooq.enums.AppRole
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.codecranachan.roster.jooq.tables.records.GuildRoleMappingRecord
import java.util.*


data class GuildModel(
    val guildRecord: GuildRecord,
    val roleMappingRecords: List<GuildRoleMapping>
) {

    val guildId: GuildId = guildRecord.guildId!!
    val guildName: String = guildRecord.name!!
    val discordId: Snowflake = guildRecord.discordId!!
    val isLinked: Boolean = guildRecord.linked == true

    fun findMatchingRoles(roleIds: List<Snowflake>): List<GuildRoleMapping> {
        return roleMappingRecords.filter { it.record.externalRoleId in roleIds }
    }
}

@JvmInline
value class GuildId(override val id: UUID) : Id {
    companion object {
        fun new(): GuildId = GuildId(newUUID7())
    }
}

data class GuildRoleMapping(
    val record: GuildRoleMappingRecord
) {
    val appRole: AppRole = record.appRole!!
}

@JvmInline
value class GuildRoleMappingId(override val id: UUID) : Id {
    companion object {
        fun new(): GuildRoleMappingId = GuildRoleMappingId(newUUID7())
    }
}
