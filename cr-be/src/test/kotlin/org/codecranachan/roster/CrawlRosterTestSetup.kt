package org.codecranachan.roster

import org.codecranachan.roster.test.AdjustableInstantSource
import org.codecranachan.roster.test.TestTimeConfig
import org.codecranachan.roster.test.discord.TestDiscordApiConfiguration
import org.jooq.DSLContext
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

    // api paths
    protected final val BASE = "/api"
    protected final val LIST_GUILDS = "$BASE/guilds/v1/guilds"
}
