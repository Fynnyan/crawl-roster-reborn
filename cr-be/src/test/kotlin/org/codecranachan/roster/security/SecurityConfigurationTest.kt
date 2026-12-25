package org.codecranachan.roster.security

import org.assertj.core.api.Assertions.assertThat
import org.codecranachan.roster.CrawlRosterTestSetup
import org.codecranachan.roster.security.SecurityConfiguration.Companion.DISCORD_AUTH_URL
import org.codecranachan.roster.security.SecurityConfiguration.Companion.DISCORD_CALLBACK_URL
import org.codecranachan.roster.test.andExpectIsOk
import org.junit.jupiter.api.Test
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.net.URI

class SecurityConfigurationTest : CrawlRosterTestSetup() {

    @Test
    fun `Discord authorization redirect includes state and the declared scopes`() {
        val result = mvc
            .get(DISCORD_AUTH_URL)
            .andExpect { status { isFound() } }
            .andReturn()

        val redirect = result.response.getHeader("Location")
        val redirectUri = URI(redirect!!)
        assertThat(redirect)
            .isNotNull()
            .startsWith("https://discord.com/oauth2/authorize?")
        assertThat(redirectUri)
            .hasParameter("client_id", "test-client-id")
            .hasParameter("response_type", "code")
            .hasParameter("scope", "identify guilds guilds.members.read")
            .hasParameter("state")
            .hasParameter("redirect_uri", "http://localhost$DISCORD_CALLBACK_URL")
    }

    @Test
    @WithMockUser
    fun `SPA can submit the readable CSRF cookie in the configured header`() {
        val tokenCookie = mvc.get("$BASE/guilds/v1/guilds")
            .andExpectIsOk()
            .andReturn()
            .response
            .getCookie("XSRF-TOKEN")!!

        mvc.post("/logout") {
            cookie(tokenCookie)
            header("X-XSRF-TOKEN", tokenCookie.value)
        }.andExpect { status { is3xxRedirection() } }
    }

}