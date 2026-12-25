package org.codecranachan.roster.domain.discord

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class GuildInviteLinkFactoryTest : CrawlRosterTestSetup() {

    @Autowired
    private lateinit var factory: GuildInviteLinkFactory

    @Test
    fun `install URL uses configured client id and selects the requested guild`() {
        val guildId = Snowflake.new()

        val uri = factory.create(guildId)

        assertThat(uri)
            .hasParameter("client_id", "test-client-id")
            .hasParameter("scope", "bot")
            .hasParameter("permissions", "2269718417378384")
            .hasParameter("guild_id", guildId.id)
            .hasParameter("disable_guild_select", "true")
    }
}