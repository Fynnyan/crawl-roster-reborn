package org.codecranachan.roster.infrastrucutre

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
@Profile(SpringProfiles.DEFAULT)
class LocalDevFrontendRedirectFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val path = request.requestURI
        val backendPaths = listOf("/api", "/login", "/oauth2", "/logout", "/error")
        val backendRequest = backendPaths.any { path == it || path.startsWith("$it/") }

        if (!backendRequest && request.method in listOf("GET", "HEAD")) {
            val query = request.queryString?.let { "?$it" } ?: ""
            response.sendRedirect("http://localhost:5173$path$query")
            return
        }
        filterChain.doFilter(request, response)
    }
}