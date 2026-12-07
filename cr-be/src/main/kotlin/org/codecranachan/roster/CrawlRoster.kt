package org.codecranachan.roster

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CrawlRoster

fun main(args: Array<String>) {
    runApplication<CrawlRoster>(*args)
}
