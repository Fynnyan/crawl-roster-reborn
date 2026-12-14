package org.codecranachan.roster

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("roster")
class CrawlRosterConfiguration(
    val guilds: GuildsConfiguration
)

data class GuildsConfiguration(
    val linkedGuildLimit: Int
)