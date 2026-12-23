package org.codecranachan.roster.domain.discord.rest

import org.codecranachan.roster.domain.discord.Snowflake

/**
 * Partial view of aa users discord guild.
 *
 * [Get Current User Guilds](https://docs.discord.com/developers/resources/user#get-current-user-guilds)
 * [Discord Guild](https://docs.discord.com/developers/resources/guild)
 */
data class UsersDiscordGuild(
    val id: Snowflake,
    val name: String,
    val owner: Boolean,
    /**
     * [Permission Doc](https://docs.discord.com/developers/topics/permissions)
     */
    val permissions: Long?,
) {
    companion object {
        private const val ADMINISTRATOR_FLAG: Long = 0x8L
    }

    fun isAdmin(): Boolean = owner || permissions?.and(ADMINISTRATOR_FLAG) != 0L
}

/**
 * Partial view of a users discord guild membership.
 *
 * [Get Current User Guild Member](https://docs.discord.com/developers/resources/user#get-current-user-guild-member)
 * [Discord Guild Member](https://docs.discord.com/developers/resources/guild#guild-member-object)
 */
data class UsersDiscordGuildMembership(
    val roles: List<Snowflake>
)