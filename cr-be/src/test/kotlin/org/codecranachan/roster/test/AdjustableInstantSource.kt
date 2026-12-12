package org.codecranachan.roster.test

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import java.time.*

class AdjustableInstantSource : InstantSource {

    private var systemInstantSource: InstantSource = InstantSource.system()
    var isSystem: Boolean = true
        private set

    @get:Synchronized
    @set:Synchronized
    private var usedInstant: InstantSource

    init {
        usedInstant = systemInstantSource
    }

    fun setTo(dateTime: LocalDateTime) {
        usedInstant = InstantSource.fixed(dateTime.toInstant(ZoneOffset.UTC))
        isSystem = false
    }
    fun setTo(dateTime: OffsetDateTime) {
        setTo(dateTime.toLocalDateTime())
    }

    fun reset() {
        usedInstant = systemInstantSource
        isSystem = true
    }

    override fun instant(): Instant = usedInstant.instant()
}

@TestConfiguration
class TestTimeConfig {

    @Bean
    @Primary
    fun adjustableInstantSource() = AdjustableInstantSource()
}