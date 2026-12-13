package org.codecranachan.roster.test.discord

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.http.HttpRequest
import org.springframework.http.client.ClientHttpRequestExecution
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.http.client.ClientHttpResponse
import org.springframework.security.core.context.SecurityContextHolder

@TestConfiguration
class TestDiscordApiConfiguration {

    class TestDiscordBearerTokenInterceptor : ClientHttpRequestInterceptor {
        override fun intercept(request: HttpRequest, body: ByteArray, execution: ClientHttpRequestExecution): ClientHttpResponse {
            val authenticatedUser = SecurityContextHolder.getContext().authentication
            if (authenticatedUser != null) {
                request.headers.setBearerAuth("token-${authenticatedUser.name}");
            }
            return execution.execute(request, body)
        }
    }

    @Primary
    @Bean
    fun testDiscordBearerTokenInterceptor(): ClientHttpRequestInterceptor {
        return TestDiscordBearerTokenInterceptor()
    }
}