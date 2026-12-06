package org.codecranachan.roster.config

import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.plugins.callid.*
import com.sksamuel.cohort.*
import kotlinx.coroutines.Dispatchers
import io.ktor.server.metrics.micrometer.*
import io.ktor.server.response.respond
import io.ktor.server.routing.*
import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry

fun Application.configureMonitoring() {
    install(CallId) {
        header(HttpHeaders.XRequestId)
        verify { callId: String ->
            callId.isNotEmpty()
        }
    }

    // ToDo: find a way to configure an alternative port for cohort so access to the endpoints can be restricted
    install(Cohort) {
        // enable runtime JVM information such as vm options and vendor name
        jvmInfo = true

        // enable an endpoint to display operating system name and version
        operatingSystem = false

        // show current system properties
        sysprops = false

        // enable an endpoint to dump the heap in hprof format
        heapDump = false

        // enable an endpoint to dump threads
        threadDump = false

        // set to true to return the detailed status of the healthcheck response
        verboseHealthCheckResponse = false

        // enable healthchecks for kubernetes
        healthcheck("/health", HealthCheckRegistry(Dispatchers.Default))
    }
    val appMicrometerRegistry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)

    install(MicrometerMetrics) {
        registry = appMicrometerRegistry
    }

    routing {
        get("/metrics-micrometer") {
            call.respond(appMicrometerRegistry.scrape())
        }
    }
}