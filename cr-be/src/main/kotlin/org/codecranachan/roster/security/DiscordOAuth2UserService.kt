package org.codecranachan.roster.security

import org.codecranachan.roster.domain.discord.asSnowflake
import org.codecranachan.roster.domain.player.DiscordUser
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_AVATAR_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_GLOBAL_NAME_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_ID_ATTRIBUTE
import org.codecranachan.roster.security.DiscordOAuth2User.Companion.DISCORD_USERNAME_ATTRIBUTE
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.user.OAuth2User

class DiscordOAuth2UserService(
    private val delegate: OAuth2UserService<OAuth2UserRequest, OAuth2User>,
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

        return DiscordOAuth2User(
            DiscordUser(
                discordId = discordId.asSnowflake(),
                discordUsername = username,
                discordHandle =  oAuth2User.getAttribute(DISCORD_GLOBAL_NAME_ATTRIBUTE),
                discordAvatarId = oAuth2User.getAttribute(DISCORD_AVATAR_ATTRIBUTE)
            )
        )
    }
}