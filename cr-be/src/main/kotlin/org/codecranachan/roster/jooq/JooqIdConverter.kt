package org.codecranachan.roster.jooq

import org.codecranachan.roster.domain.Id
import org.jooq.Converter
import java.util.*
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

class JooqIdConverter<T : Id>(val idClass: KClass<T>) : Converter<UUID, T> {

    override fun from(dbUUID: UUID?): T? {
        return dbUUID?.let { idClass.primaryConstructor?.call(it)  }
    }

    override fun to(userObject: T?): UUID? {
        return userObject?.id
    }

    override fun fromType(): Class<UUID> {
        return UUID::class.java
    }

    override fun toType(): Class<T> {
        return idClass.java
    }

}