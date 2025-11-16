package components

import org.w3c.dom.*
import org.w3c.dom.events.Event
import kotlinx.browser.document
import services.AuthService
import utils.Router

fun createAdminNavbar(router: Router): HTMLElement {
    val navbar = document.createElement("nav") as HTMLElement
    navbar.className = "navbar"
    
    if (!AuthService.isAuthenticated()) {
        return navbar // Empty navbar if not authenticated
    }
    
    val user = AuthService.getCurrentUser()
    val isAdmin = AuthService.isAdmin()
    val isAgriDept = AuthService.isAgriDept()
    
    val dashboardLink = createNavLink("Dashboard", "/dashboard") {
        router.navigate("/dashboard")
    }
    
    navbar.appendChild(dashboardLink)
    
    if (isAdmin) {
        val facilitiesLink = createNavLink("Facilities", "/facilities") {
            router.navigate("/facilities")
        }
        navbar.appendChild(facilitiesLink)
        
        val agriUsersLink = createNavLink("Agri Users", "/agri-dept-users") {
            router.navigate("/agri-dept-users")
        }
        navbar.appendChild(agriUsersLink)
    }
    
    val bookingsLink = createNavLink("Bookings", "/bookings") {
        router.navigate("/bookings")
    }
    navbar.appendChild(bookingsLink)
    
    if (isAdmin || isAgriDept) {
        val farmersLink = createNavLink("Farmers", "/farmers") {
            router.navigate("/farmers")
        }
        navbar.appendChild(farmersLink)
        
        if (isAgriDept) {
            val pendingLink = createNavLink("Pending", "/farmers/pending") {
                router.navigate("/farmers/pending")
            }
            navbar.appendChild(pendingLink)
        }
    }
    
    // User info and logout
    val userInfo = document.createElement("div") as HTMLElement
    userInfo.className = "nav-user-info"
    userInfo.innerHTML = """
        <span>${user?.username} (${user?.role})</span>
        <button id="logout-nav-btn" class="btn btn-small btn-secondary">Logout</button>
    """.trimIndent()
    
    userInfo.querySelector("#logout-nav-btn")?.addEventListener("click", { _: Event ->
        AuthService.logout()
        router.navigate("/login")
    })
    
    navbar.appendChild(userInfo)
    
    return navbar
}

private fun createNavLink(text: String, href: String, onClick: () -> Unit): HTMLElement {
    val link = document.createElement("a") as HTMLAnchorElement
    link.textContent = text
    link.href = href
    link.className = "nav-link"
    link.onclick = { event: Event ->
        event.preventDefault()
        onClick()
    }
    return link
}

