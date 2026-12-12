package org.codecranachan.roster.infrastrucutre

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.InstantSource
import java.time.ZoneOffset

/**
 * Configuration to provide a UTC clock instance for the application.
 *
 * Used in tandem with a custom [InstantSource] to provide a consistent time source for the testing.
 */
@Configuration
class TimeConfig {
    @Bean
    fun instantSource(): InstantSource = InstantSource.system()

    @Bean
    fun clock(source: InstantSource): Clock = source.withZone(ZoneOffset.UTC)
}
