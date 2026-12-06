package org.codecranachan.roster.config

import io.ktor.server.application.*
import io.ktor.server.plugins.di.*
import org.codecranachan.roster.domain.GreetingService

fun Application.configureDependencyInjection() {
    dependencies {
        provide { GreetingService { "Hello, World!" } }
    }
}
