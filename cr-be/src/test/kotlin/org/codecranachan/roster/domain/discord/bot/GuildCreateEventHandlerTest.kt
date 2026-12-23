package org.codecranachan.roster.domain.discord.bot

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.domain.guild.GuildId
import org.codecranachan.roster.domain.guild.GuildModel
import org.codecranachan.roster.domain.guild.GuildRepository
import org.codecranachan.roster.domain.guild.GuildService
import org.codecranachan.roster.jooq.tables.records.GuildRecord
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean

class GuildCreateEventHandlerTest : EventHandlerTestSetup() {

    @Autowired
    private lateinit var guildRepository: GuildRepository

    @MockitoSpyBean
    private lateinit var guildService: GuildService

    @Test
    fun `a create event creates and links an unknown guild`() {
        val discordId = Snowflake.new()
        val guildName = "New Guild"

        withLogAppender(GuildCreateEventHandler::class.java) { appender ->
            discordMockClient.emit(guildCreateEvent(discordId, guildName))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Received 'GuildCreateEvent' for unknown guild ${discordId.toDiscordSnowflake()}")
        }

        val createdGuild = guildRepository.findGuildByDiscordId(discordId)!!
        assertThat(createdGuild.guildName).isEqualTo(guildName)
        assertThat(createdGuild.isLinked).isTrue()
    }

    @Test
    fun `a create event links a known unlinked guild`() {
        val guild = setupGuild(linked = false)

        discordMockClient.emit(guildCreateEvent(guild.discordId, "Updated Discord Name"))

        val updatedGuild = guildRepository.findGuild(guild.guildId)!!
        assertThat(updatedGuild.isLinked).isTrue()
        assertThat(updatedGuild.guildName).isEqualTo(updatedGuild.guildName)
    }

    @Test
    fun `a create event is ignored for a known linked guild`() {
        val guild = setupGuild(linked = true)

        withLogAppender(GuildCreateEventHandler::class.java) { appender ->
            discordMockClient.emit(guildCreateEvent(guild.discordId, "Updated Discord Name"))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Ignore event, guild ${guild.guildId} is already linked")
        }

        verify(guildService, never()).linkGuild(any())
        verify(guildService, never()).createGuild(any())
    }

    private fun setupGuild(linked: Boolean): GuildModel =
        guildRepository.addGuild(
            GuildRecord().apply {
                guildId = GuildId.new()
                name = "Existing Guild"
                discordId = Snowflake.new()
                this.linked = linked
            }
        )
}