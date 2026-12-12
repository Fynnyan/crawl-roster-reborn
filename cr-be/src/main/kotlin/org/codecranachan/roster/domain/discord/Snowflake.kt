package org.codecranachan.roster.domain.discord

/**
 * Representation of a Discord snowflake id as string
 * .
 * [Discord snowflakes documentation](https://docs.discord.com/developers/reference#snowflakes)
 */
@JvmInline
value class Snowflake(val id: String)

fun String.asSnowflake(): Snowflake = Snowflake(this)