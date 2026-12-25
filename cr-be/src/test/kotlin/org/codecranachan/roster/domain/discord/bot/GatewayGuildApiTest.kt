package org.codecranachan.roster.domain.discord.bot

import discord4j.core.GatewayDiscordClient
import discord4j.core.`object`.entity.Role
import discord4j.core.`object`.entity.channel.Category
import discord4j.core.`object`.entity.channel.TextChannel
import discord4j.rest.http.client.ClientException
import io.netty.handler.codec.http.HttpResponseStatus
import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.domain.discord.Snowflake
import org.codecranachan.roster.infrastrucutre.RosterException
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.springframework.beans.factory.ObjectProvider
import reactor.core.publisher.Flux

class GatewayGuildApiTest {

    @Test
    fun `get guild roles via the gateway`() {
        val guildId = Snowflake.new()
        val adminRoleId = Snowflake.new()
        val adminRole = mockRole(adminRoleId, "Administrators")
        val dmRoleId = Snowflake.new()
        val dmRole = mockRole(dmRoleId, "Dungeon Master")

        val clientMock = mock<GatewayDiscordClient> {
            on { getGuildRoles(guildId.toDiscordSnowflake()) } doReturn Flux.just(adminRole, dmRole)
        }

        val roles = guildApi(clientMock).getGuildRoles(guildId)

        assertThat(roles).containsExactlyInAnyOrder(
            DiscordGuildRole(adminRoleId, "Administrators"),
            DiscordGuildRole(dmRoleId, "Dungeon Master")
        )
    }

    @Test
    fun `get guild category channels`() {
        val guildId = Snowflake.new()
        val categoryId = Snowflake.new()
        val categoryName = "events"
        val categoryCannel = mock<Category> {
            on { id } doReturn categoryId.toDiscordSnowflake()
            on { name } doReturn categoryName
        }
        val textChannel = mock<TextChannel> {
            on { id } doReturn Snowflake.new().toDiscordSnowflake()
            on { name } doReturn "Random"
        }

        val clientMock = mock<GatewayDiscordClient> {
            on { getGuildChannels(guildId.toDiscordSnowflake()) } doReturn Flux.just(textChannel, categoryCannel)
        }

        val channels = guildApi(clientMock).getGuildChannelCategories(guildId)

        assertThat(channels).containsExactly(DiscordChannel(categoryId, categoryName))
    }

    @Test
    fun `a disabled bot returns service unavailable`() {
        val provider = mock<ObjectProvider<GatewayDiscordClient>> {
            on { getIfAvailable() } doReturn null
        }

        val exception = assertThrows(RosterException::class.java) {
            GatewayGuildApi(provider).getGuildRoles(Snowflake.new())
        }

        assertThat(exception.status.value()).isEqualTo(503)
    }

    @Test
    fun `unknown guild returns not found`() {
        val exception = assertThrows(RosterException::class.java) {
            guildApiFailingWith(HttpResponseStatus.NOT_FOUND).getGuildRoles(Snowflake.new())
        }

        assertThat(exception.status.value()).isEqualTo(404)
        assertThat(exception.message).isEqualTo("Discord guild was not found")
    }

    @Test
    fun `missing access returns bad gateway with dedicated message`() {
        val exception = assertThrows(RosterException::class.java) {
            guildApiFailingWith(HttpResponseStatus.FORBIDDEN).getGuildChannelCategories(Snowflake.new())
        }

        assertThat(exception.status.value()).isEqualTo(502)
        assertThat(exception.message).isEqualTo("Bot is not a member of this Discord guild")
    }

    @Test
    fun `other discord errors return bad gateway`() {
        val exception = assertThrows(RosterException::class.java) {
            guildApiFailingWith(HttpResponseStatus.INTERNAL_SERVER_ERROR).getGuildRoles(Snowflake.new())
        }

        assertThat(exception.status.value()).isEqualTo(502)
        assertThat(exception.message).isEqualTo("Unable to read guild data from Discord")
    }

    private fun guildApiFailingWith(status: HttpResponseStatus): GatewayGuildApi {
        val clientException = mock<ClientException> {
            on { this.status } doReturn status
        }
        val clientMock = mock<GatewayDiscordClient> {
            on { getGuildRoles(any())  } doReturn Flux.error(clientException)
            on { getGuildChannels(any())  } doReturn Flux.error(clientException)
        }

        return guildApi(clientMock)
    }

    private fun guildApi(gateway: GatewayDiscordClient): GatewayGuildApi {
        val provider = mock<ObjectProvider<GatewayDiscordClient>> {
            on { getIfAvailable() } doReturn gateway
        }
        return GatewayGuildApi(provider)
    }

    private fun mockRole(id: Snowflake, name: String): Role {
        return mock<Role> {
            on { this.id } doReturn id.toDiscordSnowflake()
            on { this.name } doReturn name
        }
    }
}