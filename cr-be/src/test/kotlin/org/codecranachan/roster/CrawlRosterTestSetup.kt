package org.codecranachan.roster

import org.jooq.DSLContext
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.transaction.annotation.Transactional

@Transactional
@SpringBootTest(
    properties = [
        "spring.profiles.active=default,test"
    ]
)
@ContextConfiguration
@AutoConfigureMockMvc
abstract class CrawlRosterTestSetup {

    @Autowired
    protected lateinit var jooq: DSLContext

    @Autowired
    protected lateinit var mvc: MockMvc

    // api paths
    protected final val BASE = "/api"
    protected final val LIST_GUILDS = "$BASE/guilds/v1/guilds"
}
