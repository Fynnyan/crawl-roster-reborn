package org.codecranachan.roster.jooq

import java.time.Clock
import java.time.OffsetDateTime

interface AuditColumns {
    var createdAt: OffsetDateTime?
    var updatedAt: OffsetDateTime?

    fun setCreated(clock: Clock) {
        val now = OffsetDateTime.now(clock)
        createdAt = now
        updatedAt = now
    }

    fun setUpdated(clock: Clock) {
        updatedAt = OffsetDateTime.now(clock)
    }
}