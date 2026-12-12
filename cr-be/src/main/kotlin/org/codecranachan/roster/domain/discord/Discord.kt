package org.codecranachan.roster.domain.discord

data class UsersDiscordGuild(
    val id: Snowflake,
    val name: String,
    val owner: Boolean,
    /**
     * [Permission Doc](https://docs.discord.com/developers/topics/permissions)
     */
    val permissions: Long?,
    val roles: List<String>
) {
    companion object {
        private const val ADMINISTRATOR_FLAG: Long = 0x8L
    }

    fun isAdmin(): Boolean = owner || permissions?.and(ADMINISTRATOR_FLAG) != 0L
}