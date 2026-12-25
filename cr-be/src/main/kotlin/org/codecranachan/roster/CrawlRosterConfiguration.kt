package org.codecranachan.roster

import discord4j.rest.util.Permission
import discord4j.rest.util.PermissionSet
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("roster")
class CrawlRosterConfiguration(
    val guilds: GuildsConfiguration,
    val discord: DiscordConfiguration,
)

data class GuildsConfiguration(
    val linkedGuildLimit: Int
)

data class DiscordConfiguration(
    val clientId: String,
    val authorizeUrl: String,
){
    /**
     * See the arc docs "Bot Permissions" for the permission documentation.
     * Applied on initial registration, any change need to be done by the admin in the guild settings.
     */
    private val botPermissions = PermissionSet.of(
        Permission.ADD_REACTIONS,
        Permission.VIEW_CHANNEL,
        Permission.MANAGE_CHANNELS,
        Permission.SEND_MESSAGES,
        Permission.CREATE_PUBLIC_THREADS,
        Permission.SEND_MESSAGES_IN_THREADS,
        Permission.MANAGE_THREADS,
        Permission.PIN_MESSAGES,
        Permission.CREATE_EVENTS,
        Permission.MENTION_EVERYONE,
    )
    val botPermissionValue: Long = botPermissions.rawValue
}