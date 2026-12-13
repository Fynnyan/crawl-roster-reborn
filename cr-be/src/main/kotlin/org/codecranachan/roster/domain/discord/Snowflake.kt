package org.codecranachan.roster.domain.discord

import kotlin.random.Random
import kotlin.random.nextULong

/**
 * Representation of a Discord snowflake id as string.
 *
 * A Snowflake is 64bit unsigned integer, in API they are represented as strings.
 * [Discord snowflakes documentation](https://docs.discord.com/developers/reference#snowflakes)
 */
@JvmInline
value class Snowflake(val id: String) {
    companion object {
        fun new(): Snowflake = Snowflake(Random.nextULong().toString())
    }
}

fun String.asSnowflake(): Snowflake = Snowflake(this)