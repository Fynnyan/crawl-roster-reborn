package org.codecranachan.roster.security

import org.codecranachan.roster.domain.player.PlayerRegistration
import org.codecranachan.roster.domain.player.PlayerService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.user.OAuth2User

class DiscordOAuth2UserService(
    private val delegate: OAuth2UserService<OAuth2UserRequest, OAuth2User>,
    private val playerService: PlayerService,
) : OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oAuth2User: OAuth2User = delegate.loadUser(userRequest)
            ?: throw OAuth2AuthenticationException(
                OAuth2Error("invalid_user_info", "Discord user info request returned no user", null),
            )
        val discordId = oAuth2User.getAttribute<String>(DISCORD_ID_ATTRIBUTE)
            ?: throw OAuth2AuthenticationException(
                OAuth2Error("invalid_user_info", "Discord id for user not set", null),
            )
        val username = oAuth2User.getAttribute<String>(DISCORD_USERNAME_ATTRIBUTE)
            ?: throw OAuth2AuthenticationException(
                OAuth2Error("invalid_user_info", "Discord username not set", null),
            )
        val globalName = oAuth2User.getAttribute<String>(DISCORD_GLOBAL_NAME_ATTRIBUTE)
        val newPlayer = PlayerRegistration(
            playerName = globalName ?: username,
            discordId = discordId,
            discordHandle = username,
            discordAvatarId = oAuth2User.getAttribute(DISCORD_AVATAR_ATTRIBUTE)
        )

        if (playerService.getPlayerByDiscordId(discordId) == null) {
            playerService.registerPlayer(newPlayer)
        }

        return oAuth2User
    }

    companion object {
        const val DISCORD_ID_ATTRIBUTE = "id"
        const val DISCORD_GLOBAL_NAME_ATTRIBUTE = "global_name"
        const val DISCORD_AVATAR_ATTRIBUTE = "avatar"
        const val DISCORD_USERNAME_ATTRIBUTE = "username"
    }

}