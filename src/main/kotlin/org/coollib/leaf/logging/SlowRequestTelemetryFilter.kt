package org.coollib.leaf.logging

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.concurrent.TimeUnit

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 30)
class SlowRequestMdcFilter : OncePerRequestFilter() {

    companion object {
        private const val MDC_METHOD_KEY = "http.method"
        private const val MDC_PATH_KEY = "url.path"
        private const val MDC_DURATION_MS_KEY = "duration_ms"
        private const val MDC_STATUS_CODE_KEY = "http.status_code"

        private val slowRequestLogger = LoggerFactory.getLogger(SlowRequestMdcFilter::class.java)
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val startNs = System.nanoTime()

        try {
            filterChain.doFilter(request, response)
        } finally {
            val durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs)
            val addedKeys = mutableListOf<String>()

            fun putIfPresent(key: String, value: Any?) {
                if (value != null) {
                    val str = value.toString()
                    if (str.isNotBlank()) {
                        MDC.put(key, str)
                        addedKeys.add(key)
                    }
                }
            }

            try {
                putIfPresent(MDC_METHOD_KEY, request.method)
                putIfPresent(MDC_PATH_KEY, request.requestURI)
                putIfPresent(MDC_DURATION_MS_KEY, durationMs)
                putIfPresent(MDC_STATUS_CODE_KEY, response.status)

                slowRequestLogger.debug("slow_request")
            } finally {
                for (i in addedKeys.lastIndex downTo 0) {
                    MDC.remove(addedKeys[i])
                }
            }
        }
    }
}