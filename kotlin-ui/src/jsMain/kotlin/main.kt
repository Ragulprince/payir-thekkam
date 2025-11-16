import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import utils.Router
import components.createAdminNavbar
import pages.admin.*
import pages.admin.renderAgriDeptUsersPage
import services.AuthService

fun main() {
    val router = Router()
    val root = (document.getElementById("root") ?: document.body) as HTMLElement
    
    // Clear any existing content
    root.innerHTML = ""
    
    // Create content container
    val content = document.createElement("main") as HTMLElement
    content.id = "app-content"
    
    fun renderPage(renderFn: () -> HTMLElement) {
        root.innerHTML = ""
        
        // Only show navbar if authenticated
        if (AuthService.isAuthenticated()) {
            val navbar = createAdminNavbar(router)
            root.appendChild(navbar)
        }
        
        root.appendChild(content)
        content.innerHTML = ""
        content.appendChild(renderFn())
    }
    
    // Login route - public
    router.route("/login") {
        renderPage { renderLoginPage(router) }
    }
    
    // Protected routes - require authentication
    router.route("/") {
        if (AuthService.isAuthenticated()) {
            router.navigate("/dashboard")
        } else {
            router.navigate("/login")
        }
    }
    
    router.route("/dashboard") {
        renderPage { renderDashboardPage(router) }
    }
    
    // Agri Dept Users Management (Admin only)
    router.route("/agri-dept-users") {
        renderPage { renderAgriDeptUsersPage(router) }
    }
    
    // Facilities routes (Admin only)
    router.route("/facilities") {
        renderPage { renderFacilitiesPage(router) }
    }
    
    router.route("/facilities/new") {
        renderPage { renderFacilityForm(router, null) }
    }
    
    router.routeWithParam("/facilities/:id") { path ->
        val facilityId = extractParam(path, "id")
        renderPage { renderFacilityDetails(router, facilityId) }
    }
    
    router.routeWithParam("/facilities/:id/edit") { path ->
        val facilityId = extractParam(path, "id")
        // For edit, we need to load facility first, but for now just show form
        renderPage { renderFacilityForm(router, null) }
    }
    
    // Bookings routes
    router.route("/bookings") {
        renderPage { renderBookingsPage(router) }
    }
    
    router.routeWithParam("/bookings/:id") { path ->
        val bookingId = extractParam(path, "id")
        renderPage { renderBookingDetails(router, bookingId) }
    }
    
    // Farmers routes
    router.route("/farmers") {
        renderPage { renderFarmersPage(router, null, "all") }
    }
    
    router.route("/farmers/pending") {
        renderPage { renderFarmersPage(router, null, "pending") }
    }
    
    router.routeWithParam("/farmers/:id") { path ->
        val farmerId = extractParam(path, "id")
        renderPage { renderFarmerDetails(router, farmerId) }
    }
    
    // Default route
    router.setDefaultRoute("/")
    
    // Start router
    router.start()
    
    // Check if user should be redirected to login
    if (!AuthService.isAuthenticated() && router.getCurrentPath() != "/login") {
        router.navigate("/login")
    }
}

private fun extractParam(path: String, paramName: String): String {
    // Extract parameter from path like /facilities/abc123 -> extract abc123
    val parts = path.split("/").filter { it.isNotEmpty() }
    // For routes like /facilities/:id, we expect /facilities/abc123
    // So we need to find the value after the route prefix
    if (parts.size >= 2) {
        // Return the last part (the ID)
        return parts.last()
    }
    return ""
}
