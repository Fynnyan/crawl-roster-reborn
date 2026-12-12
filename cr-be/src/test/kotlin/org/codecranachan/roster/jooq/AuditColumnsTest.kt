package org.codecranachan.roster.jooq

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.jooq.tables.records.PlayerRecord
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset.UTC

class AuditColumnsTest {

    private val dateTime =
        LocalDateTime
            .of(2026, 12, 1, 12, 0)
            .atOffset(UTC)

    private val clock = Clock.fixed(dateTime.toInstant(), UTC)

    @Test
    fun `The default setCreated method correctly set the createdAt and updatedAt value`() {
        val record = PlayerRecord()
        record.setCreated(clock)
        assertThat(record.createdAt).isEqualTo(dateTime)
        assertThat(record.updatedAt).isEqualTo(dateTime)
    }

    @Test
    fun `The default setUpdated method set the createdAt and updatedAt value`() {
        val record = PlayerRecord().apply {
            createdAt = OffsetDateTime.MIN
        }

        record.setUpdated(clock)
        assertThat(record.createdAt).isEqualTo(OffsetDateTime.MIN)
        assertThat(record.updatedAt).isEqualTo(dateTime)
    }
}