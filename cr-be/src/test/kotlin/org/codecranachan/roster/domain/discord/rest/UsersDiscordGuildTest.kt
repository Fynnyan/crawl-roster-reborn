package org.codecranachan.roster.domain.discord.rest

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.domain.discord.Snowflake
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class UsersDiscordGuildTest {

    @Test
    fun `isAdmin correctly returns true if the user is the guild owner`() {
        assertThat(
            UsersDiscordGuild(
                id = Snowflake.new(),
                name = "Guild",
                permissions = 0,
                owner = true
            ).isAdmin()
        ).isTrue()
    }

    @ParameterizedTest
    @ValueSource(longs = [8L, 18014398509481983L])
    fun `isAdmin correctly returns true if the user is admin via permissions`(
        permissions: Long
    ) {
        assertThat(
            UsersDiscordGuild(
                id = Snowflake.new(),
                name = "Guild",
                permissions = permissions,
                owner = false
            ).isAdmin()
        ).isTrue()
    }

    @ParameterizedTest
    @ValueSource(longs = [0L, 22L, 2222085186768449L])
    fun `isAdmin correctly returns false if the user is not and admin via permissions`(
        permissions: Long
    ) {
        assertThat(
            UsersDiscordGuild(
                id = Snowflake.new(),
                name = "Guild",
                permissions = permissions,
                owner = false
            ).isAdmin()
        ).isFalse()
    }
}