package org.codecranachan.roster.domain.discord.bot

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.guild.GuildId
import org.codecranachan.roster.domain.guild.GuildModel
import org.codecranachan.roster.domain.guild.GuildRepository
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class GuildDeletedEventHandlerTest : EventHandlerTestSetup() {

    @Autowired
    private lateinit var guildRepository: GuildRepository

    @Test
    fun `an unavailable guild event does not unlink the guild`() {
        val guild = setupLinkedGuild()

        withLogAppender(GuildDeletedEventHandler::class.java) { appender ->
            discordMockClient.emit(guildDeleteEvent(guild.discordId, unavailable = true))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Guild is not available in discord, not able to receive events")
        }

        assertThat(guildRepository.findGuild(guild.guildId)!!.guildRecord.linked).isTrue()
    }

    @Test
    fun `a guild deleted event unlinks the guild`() {
        val guild = setupLinkedGuild()

        withLogAppender(GuildDeletedEventHandler::class.java) { appender ->
            discordMockClient.emit(guildDeleteEvent(guild.discordId, unavailable = false))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Guild disconnected the bot - unlink the guild")
        }

        assertThat(guildRepository.findGuild(guild.guildId)!!.guildRecord.linked).isFalse()
    }

    private fun setupLinkedGuild(): GuildModel =
        guildRepository.addGuild(
            GuildRecord().apply {
                guildId = GuildId.new()
                name = "Deleted Guild"
                discordId = Snowflake.new()
                linked = true
            }
        )
}
