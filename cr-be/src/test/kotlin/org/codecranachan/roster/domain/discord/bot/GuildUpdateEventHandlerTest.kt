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

class GuildUpdateEventHandlerTest : EventHandlerTestSetup() {

    @Autowired
    private lateinit var guildRepository: GuildRepository

    @MockitoSpyBean
    private lateinit var guildService: GuildService

    @Test
    fun `an update event updates the name of a linked guild`() {
        val guild = setupGuild(linked = true)
        val updatedName = "Updated Guild"

        discordMockClient.emit(guildUpdateEvent(guild.discordId, updatedName))

        val updatedGuild = guildRepository.findGuild(guild.guildId)!!
        assertThat(updatedGuild.guildName).isEqualTo(updatedName)
    }

    @Test
    fun `an update event leaves an unchanged linked guild unchanged`() {
        val guild = setupGuild(linked = true)

        discordMockClient.emit(guildUpdateEvent(guild.discordId, guild.guildName))

        val updatedGuild = guildRepository.findGuild(guild.guildId)!!
        assertThat(updatedGuild.guildName).isEqualTo(guild.guildName)
    }

    @Test
    fun `an update event is ignored for an unlinked guild`() {
        val guild = setupGuild(linked = false)

        withLogAppender(GuildUpdateEventHandler::class.java) { appender ->
            discordMockClient.emit(guildUpdateEvent(guild.discordId, "Updated Discord Name"))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Received 'GuildUpdateEvent' for unknown or unlinked guild ${guild.discordId}")
        }

        val unlinkedGuild = guildRepository.findGuild(guild.guildId)!!
        assertThat(unlinkedGuild.guildName).isEqualTo(guild.guildName)
        assertThat(unlinkedGuild.isLinked).isFalse()
    }

    @Test
    fun `an update event for an unknown guild is ignored`() {
        val discordId = Snowflake.new()

        withLogAppender(GuildUpdateEventHandler::class.java) { appender ->
            discordMockClient.emit(guildUpdateEvent(discordId, "Unknown Guild"))

            assertThat(appender.list.map { it.formattedMessage })
                .containsExactly("Received 'GuildUpdateEvent' for unknown or unlinked guild $discordId")
        }

        verify(guildService, never()).updateGuild(any())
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