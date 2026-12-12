package org.codecranachan.roster.jooq

import org.codecranachan.roster.domain.Id
import org.codecranachan.roster.domain.discord.Snowflake
import org.jooq.Converter
import java.util.*
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

class JooqIdConverter<T : Id>(val idClass: KClass<T>) : Converter<UUID, T> {
    override fun from(dbUUID: UUID?): T? = dbUUID?.let { idClass.primaryConstructor?.call(it) }
    override fun to(id: T?): UUID? = id?.id
    override fun fromType(): Class<UUID> = UUID::class.java
    override fun toType(): Class<T> = idClass.java

}


class JooqSnowflakeConverter : Converter<String, Snowflake> {
    override fun from(dbid: String?): Snowflake? = dbid?.let { Snowflake(it) }
    override fun to(id: Snowflake?): String? = id?.id
    override fun fromType(): Class<String> = String::class.java
    override fun toType(): Class<Snowflake> = Snowflake::class.java
}
