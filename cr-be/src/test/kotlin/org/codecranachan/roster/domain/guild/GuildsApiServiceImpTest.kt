package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.test.andExpectIsOk
import org.codecranachan.roster.test.andExpectIsUnauthorized
import org.codecranachan.roster.test.andExpectJson
import org.junit.jupiter.api.Test
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.get

class GuildsApiTest : CrawlRosterTestSetup() {

    @Test
    @WithMockUser
    fun `can get the guilds list`() {
        mvc.get(LIST_GUILDS)
            .andExpectIsOk()
            .andExpectJson(
                //language=json
                """
                {
                  "guilds": [
                    {
                      "name": "Test"
                    }
                  ]
                }                
                """.trimIndent())
    }

    @Test
    fun `anonymous API requests are unauthorized`() {
        mvc
            .get(LIST_GUILDS)
            .andExpectIsUnauthorized()
    }
}