package org.coollib.leaf.logging

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.core.annotation.Order
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
@Order(20)
class UserMdcFilter : OncePerRequestFilter() {

    companion object {
        private const val MDC_USER_KEY = "user.name"
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        var addedUser = false

        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication != null && authentication.isAuthenticated) {
            val principal = authentication.principal
            val username = when (principal) {
                is UserDetails -> principal.username
                is String -> principal.takeIf { it != "anonymousUser" }
                else -> authentication.name?.takeIf { it != "anonymousUser" }
            }

            if (!username.isNullOrBlank()) {
                MDC.put(MDC_USER_KEY, username)
                addedUser = true
            }
        }

        try {
            filterChain.doFilter(request, response)
        } finally {
            if (addedUser) {
                MDC.remove(MDC_USER_KEY)
            }
        }
    }
}