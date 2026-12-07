package org.codecranachan.roster

import org.jooq.DSLContext
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
abstract class CrawlRosterTestSetup {

    @Autowired
    protected lateinit var jooq: DSLContext

}
