package org.codecranachan.roster.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.codecranachan.roster.domain.player.PlayerService
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler

class DiscordAuthenticationSuccessHandler(
    private val playerService: PlayerService
) : AuthenticationSuccessHandler {

    // always redirect to the home page
    val defaultSuccessHandler = SimpleUrlAuthenticationSuccessHandler("/")

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val authenticatedUser = authentication.principal as DiscordOAuth2User

        val player = playerService.syncPlayerData(authenticatedUser.discordUser)
        playerService.syncGuildMembership(player.playerId)

        defaultSuccessHandler.onAuthenticationSuccess(request, response, authentication)
    }
}