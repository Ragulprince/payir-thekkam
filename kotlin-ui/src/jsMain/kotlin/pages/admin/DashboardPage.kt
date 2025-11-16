package pages.admin

import org.w3c.dom.*
import org.w3c.dom.events.Event
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import services.ApiServiceFactory
import services.AuthService
import utils.Router
import utils.alert

fun renderDashboardPage(router: Router): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "dashboard-container"
    
    if (!AuthService.isAuthenticated()) {
        router.navigate("/login")
        return container
    }
    
    val user = AuthService.getCurrentUser()
    val isAdmin = AuthService.isAdmin()
    
    container.innerHTML = """
        <div class="dashboard-header">
            <h1>Dashboard</h1>
            <div class="user-info">
                <span>Welcome, <strong>${user?.username}</strong> (${user?.role})</span>
                <button id="logout-btn" class="btn btn-secondary">Logout</button>
            </div>
        </div>
        
        <div class="stats-grid">
            <div class="stat-card">
                <h3>Facilities</h3>
                <p id="facilities-count">Loading...</p>
                <a href="#" id="view-facilities">View All</a>
            </div>
            <div class="stat-card">
                <h3>Bookings</h3>
                <p id="bookings-count">Loading...</p>
                <a href="#" id="view-bookings">View All</a>
            </div>
            <div class="stat-card">
                <h3>Farmers</h3>
                <p id="farmers-count">Loading...</p>
                <a href="#" id="view-farmers">View All</a>
            </div>
            ${if (isAdmin) {
                """
                <div class="stat-card">
                    <h3>Pending Approvals</h3>
                    <p id="pending-count">Loading...</p>
                    <a href="#" id="view-pending">View All</a>
                </div>
                """.trimIndent()
            } else ""}
        </div>
        
        <div class="quick-actions">
            <h2>Quick Actions</h2>
            <div class="action-buttons">
                ${if (isAdmin) {
                    """
                    <button class="btn btn-primary" id="add-facility-btn">Add New Facility</button>
                    <button class="btn btn-primary" id="view-all-facilities-btn">Manage Facilities</button>
                    """.trimIndent()
                } else ""}
                <button class="btn btn-primary" id="view-all-bookings-btn">View Bookings</button>
                ${if (!isAdmin) {
                    """
                    <button class="btn btn-primary" id="view-pending-farmers-btn">Pending Farmer Approvals</button>
                    <button class="btn btn-primary" id="view-pending-docs-btn">Pending Documents</button>
                    """.trimIndent()
                } else ""}
            </div>
        </div>
    """.trimIndent()
    
    // Load stats
    val scope = MainScope()
    scope.launch {
        val apiService = ApiServiceFactory.create()
        
        // Load facilities count
        apiService.getFacilities().data?.let {
            document.getElementById("facilities-count")?.textContent = "${it.total} facilities"
        }
        
        // Load bookings count
        apiService.getBookings().data?.let {
            document.getElementById("bookings-count")?.textContent = "${it.total} bookings"
        }
        
        // Load farmers count
        apiService.getFarmers().data?.let {
            document.getElementById("farmers-count")?.textContent = "${it.total} farmers"
        }
        
        // Load pending count (for admin)
        if (isAdmin) {
            apiService.getPendingFarmers().data?.let {
                document.getElementById("pending-count")?.textContent = "${it.size} pending"
            }
        }
    }
    
    // Event handlers
    container.querySelector("#logout-btn")?.addEventListener("click", { _: Event ->
        AuthService.logout()
        router.navigate("/login")
    })
    
    container.querySelector("#view-facilities")?.addEventListener("click", { _: Event ->
        router.navigate("/facilities")
    })
    
    container.querySelector("#view-bookings")?.addEventListener("click", { _: Event ->
        router.navigate("/bookings")
    })
    
    container.querySelector("#view-farmers")?.addEventListener("click", { _: Event ->
        router.navigate("/farmers")
    })
    
    if (isAdmin) {
        container.querySelector("#add-facility-btn")?.addEventListener("click", { _: Event ->
            router.navigate("/facilities/new")
        })
        
        container.querySelector("#view-all-facilities-btn")?.addEventListener("click", { _: Event ->
            router.navigate("/facilities")
        })
        
        container.querySelector("#view-pending")?.addEventListener("click", { _: Event ->
            router.navigate("/farmers/pending")
        })
    } else {
        container.querySelector("#view-pending-farmers-btn")?.addEventListener("click", { _: Event ->
            router.navigate("/farmers/pending")
        })
        
        container.querySelector("#view-pending-docs-btn")?.addEventListener("click", { _: Event ->
            router.navigate("/documents/pending")
        })
    }
    
    container.querySelector("#view-all-bookings-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/bookings")
    })
    
    return container
}

