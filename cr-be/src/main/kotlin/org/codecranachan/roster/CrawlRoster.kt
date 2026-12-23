package org.codecranachan.roster

import org.codecranachan.roster.domain.discord.rest.DiscordRestClientConfiguration
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(
    DiscordRestClientConfiguration::class,
    CrawlRosterConfiguration::class
)
class CrawlRoster

fun main(args: Array<String>) {
    runApplication<CrawlRoster>(*args)
}
