package org.codecranachan.roster

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import discord4j.core.event.domain.Event
import org.codecranachan.roster.test.AdjustableInstantSource
import org.codecranachan.roster.test.TestTimeConfig
import org.codecranachan.roster.test.discord.TestDiscordApiConfiguration
import org.codecranachan.roster.test.discord.bot.GatewayDiscordClientTestFixture
import org.jooq.DSLContext
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.transaction.annotation.Transactional
import org.wiremock.spring.EnableWireMock

@Transactional
@SpringBootTest(
    properties = [
        "spring.profiles.active=default,test"
    ]
)
@ContextConfiguration
@AutoConfigureMockMvc
@EnableWireMock
@Import(TestTimeConfig::class, TestDiscordApiConfiguration::class)
abstract class CrawlRosterTestSetup {

    @Autowired
    protected lateinit var jooq: DSLContext

    @Autowired
    protected lateinit var mvc: MockMvc

    @Autowired
    protected lateinit var adjustableInstantSource: AdjustableInstantSource

    @Autowired
    protected lateinit var registrations: ClientRegistrationRepository

    @Autowired
    protected lateinit var discordMockClient: GatewayDiscordClientTestFixture<Event>

    protected fun <C> withLogAppender(clazz: Class<C>, test: (ListAppender<ILoggingEvent>) -> Unit) {
        val logger = LoggerFactory.getLogger(clazz) as Logger
        val appender = ListAppender<ILoggingEvent>()
        appender.start()
        logger.addAppender(appender)
        try {
            test(appender)
        } finally {
            logger.detachAppender(appender)
            appender.stop()
        }
    }

    // api paths
    protected final val BASE = "/api"
    protected final val LIST_GUILDS = "$BASE/guilds/v1/guilds"
}
