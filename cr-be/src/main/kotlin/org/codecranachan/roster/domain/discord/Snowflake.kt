package org.codecranachan.roster.domain.discord

import kotlin.random.Random
import kotlin.random.nextULong
import discord4j.common.util.Snowflake as DiscordSnowflake

/**
 * Representation of a Discord snowflake id as string.
 *
 * A Snowflake is 64bit unsigned integer, in API they are represented as strings.
 * [Discord snowflakes documentation](https://docs.discord.com/developers/reference#snowflakes)
 */
@JvmInline
value class Snowflake(val id: String) {

    fun toDiscordSnowflake(): DiscordSnowflake = DiscordSnowflake.of(id)

    companion object {
        fun new(): Snowflake = Snowflake(Random.nextULong().toString())
        fun fromDiscordSnowflake(discordId: DiscordSnowflake): Snowflake =
            discordId.asString().asSnowflake()
    }
}

fun String.asSnowflake(): Snowflake = Snowflake(this)