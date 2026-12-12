package org.codecranachan.roster.security

import org.codecranachan.roster.domain.player.PlayerService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint

@Configuration
@EnableWebSecurity
class SecurityConfiguration {

    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        discordOAuth2UserService: DiscordOAuth2UserService,
    ): SecurityFilterChain {
        http {
            authorizeHttpRequests {
                // routing for the api
                authorize("/api/**", authenticated)
                // routing for the served web frontend - permit all
                // ToDo: check the routes and how the resources are served, configure an explicit allow list?
                authorize("/**", permitAll)
                // is kinda redundant as the previous route permits all, keep it anyway
                authorize(anyRequest, authenticated)
            }
            oauth2Login {
                defaultSuccessUrl("/", true)
                userInfoEndpoint {
                    userService = discordOAuth2UserService
                }
            }
            sessionManagement {
                sessionCreationPolicy = SessionCreationPolicy.IF_REQUIRED
            }
            exceptionHandling {
                authenticationEntryPoint = HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
            }
            csrf {}
        }
        return http.build()
    }

    @Bean
    fun discordOAuth2UserService(playerService: PlayerService): DiscordOAuth2UserService {
        return DiscordOAuth2UserService(DefaultOAuth2UserService(), playerService)
    }

    companion object {
        const val DISCORD_CALLBACK_URL = "/login/oauth2/code/discord"
        const val DISCORD_AUTH_URL = "/oauth2/authorization/discord"
        const val AUTH_ROLE_PLAYER: String = "ROLE_PLAYER"
    }
}