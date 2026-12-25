package org.codecranachan.roster.security

import org.codecranachan.roster.domain.player.PlayerService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizedClientManager
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint

@Configuration
@EnableWebSecurity
class SecurityConfiguration {

    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        discordOAuth2UserService: DiscordOAuth2UserService,
        discordAuthenticationSuccessHandler: DiscordAuthenticationSuccessHandler,
    ): SecurityFilterChain {
        // the kotlin dsl doesn't expose the build in csrf config for spa, call it the old way.
        http.csrf { it.spa() }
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
                authenticationSuccessHandler = discordAuthenticationSuccessHandler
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
        }
        return http.build()
    }

    @Bean
    fun discordOAuth2UserService(): DiscordOAuth2UserService {
        return DiscordOAuth2UserService(DefaultOAuth2UserService())
    }

    @Bean
    fun discordAuthenticationSuccessHandler(playerService: PlayerService): DiscordAuthenticationSuccessHandler {
        return DiscordAuthenticationSuccessHandler(playerService)
    }

    @Bean
    fun authorizedClientManager(
        clientRegistrationRepository: ClientRegistrationRepository,
        authorizedClientRepository: OAuth2AuthorizedClientRepository,
    ): OAuth2AuthorizedClientManager {
        return DefaultOAuth2AuthorizedClientManager(clientRegistrationRepository, authorizedClientRepository).apply {
            setAuthorizedClientProvider(
                OAuth2AuthorizedClientProviderBuilder.builder()
                    .refreshToken()
                    .build()
            )
        }
    }

    companion object {
        const val DISCORD_CALLBACK_URL = "/login/oauth2/code/discord"
        const val DISCORD_AUTH_URL = "/oauth2/authorization/discord"
        const val DISCORD_PROVIDER_ID: String = "discord"
    }
}