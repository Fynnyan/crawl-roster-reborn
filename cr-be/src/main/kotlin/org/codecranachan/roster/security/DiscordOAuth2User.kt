package org.codecranachan.roster.security

import org.codecranachan.roster.domain.player.DiscordUser
import org.codecranachan.roster.jooq.enums.AppRole
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.core.user.OAuth2User
import java.io.Serializable

data class DiscordOAuth2User(
    val discordUser: DiscordUser
) : OAuth2User, Serializable {

    private val serialVersionUID: Long = 55L

    override fun getAttributes(): Map<String, Any> {
        return mapOf(
            DISCORD_ID_ATTRIBUTE to discordUser.discordId,
            DISCORD_USERNAME_ATTRIBUTE to discordUser.discordUsername,
            DISCORD_GLOBAL_NAME_ATTRIBUTE to (discordUser.discordHandle ?: ""),
            DISCORD_AVATAR_ATTRIBUTE to (discordUser.discordAvatarId ?: ""),
        )
    }

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return listOf(SimpleGrantedAuthority(DEFAULT_ROSTER_AUTHORITY))
    }

    override fun getName(): String {
        return DISCORD_ID_ATTRIBUTE
    }

    companion object {
        val DEFAULT_ROSTER_AUTHORITY = "ROLE_${AppRole.PLAYER.literal}"
        const val DISCORD_ID_ATTRIBUTE = "id"
        const val DISCORD_GLOBAL_NAME_ATTRIBUTE = "global_name"
        const val DISCORD_AVATAR_ATTRIBUTE = "avatar"
        const val DISCORD_USERNAME_ATTRIBUTE = "username"
    }
}