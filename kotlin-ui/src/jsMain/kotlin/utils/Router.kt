package utils

import kotlinx.browser.window

typealias RouteHandler = () -> Unit
typealias RouteHandlerWithPath = (String) -> Unit

class Router {
    private val routes = mutableMapOf<String, RouteHandler>()
    private val paramRoutes = mutableMapOf<String, RouteHandlerWithPath>()
    private var defaultRoute: String? = null

    fun route(path: String, handler: RouteHandler) {
        routes[path] = handler
    }
    
    fun routeWithParam(path: String, handler: RouteHandlerWithPath) {
        // Store routes with parameters (e.g., "/facilities/:id")
        paramRoutes[path] = handler
    }

    fun setDefaultRoute(path: String) {
        defaultRoute = path
    }

    fun navigate(path: String) {
        // First try exact match
        val exactHandler = routes[path]
        if (exactHandler != null) {
            window.history.pushState(null, "", path)
            exactHandler()
            return
        }
        
        // Then try param routes
        for ((routePattern, handler) in paramRoutes) {
            if (matchesRoute(routePattern, path)) {
                window.history.pushState(null, "", path)
                handler(path)
                return
            }
        }
        
        // Fallback to default
        val defaultHandler = routes[defaultRoute]
        if (defaultHandler != null) {
            window.history.pushState(null, "", defaultRoute)
            defaultHandler()
        } else {
            println("Route not found: $path")
        }
    }
    
    private fun matchesRoute(pattern: String, path: String): Boolean {
        val patternParts = pattern.split("/")
        val pathParts = path.split("/")
        
        if (patternParts.size != pathParts.size) return false
        
        for (i in patternParts.indices) {
            if (patternParts[i].startsWith(":")) continue
            if (patternParts[i] != pathParts[i]) return false
        }
        
        return true
    }

    fun start() {
        // Handle browser back/forward buttons
        window.onpopstate = {
            val path = window.location.pathname.ifEmpty { "/" }
            navigate(path)
        }

        // Navigate to current path on load
        val initialPath = window.location.pathname.ifEmpty { "/" }
        navigate(initialPath)
    }

    fun getCurrentPath(): String = window.location.pathname
}
