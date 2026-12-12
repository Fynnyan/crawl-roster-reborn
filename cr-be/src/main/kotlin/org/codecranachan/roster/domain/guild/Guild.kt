package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.codecranachan.roster.jooq.tables.records.GuildRoleMappingRecord


data class GuildModel(
    val guildRecord: GuildRecord,
    val roleMappingRecords: List<GuildRoleMappingRecord>
)