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
import utils.asHTMLSelectElement

fun renderBookingsPage(router: Router, bookingId: String? = null): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "bookings-container"
    
    if (!AuthService.isAuthenticated()) {
        router.navigate("/login")
        return container
    }
    
    if (bookingId != null) {
        return renderBookingDetails(router, bookingId)
    }
    
    container.innerHTML = """
        <div class="page-header">
            <h1>Bookings Management</h1>
        </div>
        
        <div class="filters">
            <select id="status-filter">
                <option value="">All Status</option>
                <option value="PENDING">Pending</option>
                <option value="CONFIRMED">Confirmed</option>
                <option value="CANCELLED">Cancelled</option>
                <option value="COMPLETED">Completed</option>
            </select>
            <input type="text" id="farmer-search" placeholder="Search by farmer name...">
            <button id="apply-filters-btn" class="btn btn-secondary">Apply Filters</button>
        </div>
        
        <div id="bookings-list" class="bookings-list">
            <p>Loading bookings...</p>
        </div>
        
        <div id="pagination" class="pagination"></div>
    """.trimIndent()
    
    var currentPage = 1
    val limit = 10
    
    fun loadBookings(page: Int = 1) {
        val scope = MainScope()
        scope.launch {
            val statusFilter = container.querySelector("#status-filter")?.asHTMLSelectElement()?.value ?: ""
            
            val apiService = ApiServiceFactory.create()
            val response = apiService.getBookings(
                page = page,
                limit = limit,
                status = if (statusFilter.isEmpty()) null else statusFilter
            )
            
            val listDiv = container.querySelector("#bookings-list") as HTMLElement
            
            if (response.success && response.data != null) {
                val bookings = response.data!!.bookings
                
                if (bookings.isEmpty()) {
                    listDiv.innerHTML = "<div style='text-align: center; padding: 3rem; color: var(--text-secondary);'><p style='font-size: 1.2rem;'>No bookings found.</p></div>"
                } else {
                    listDiv.innerHTML = """
                        <div class="data-table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Booking ID</th>
                                        <th>Farmer</th>
                                        <th>Facility</th>
                                        <th>Crop</th>
                                        <th>Quantity</th>
                                        <th>Status</th>
                                        <th>Start Date</th>
                                        <th>Total Price</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    ${bookings.joinToString("") { booking ->
                                        """
                                        <tr data-id="${booking.id}">
                                            <td><strong>#${booking.id.substring(0, 8)}</strong></td>
                                            <td>${booking.farmerName ?: "N/A"}</td>
                                            <td>${booking.facilityName ?: "N/A"}</td>
                                            <td>${booking.cropType}</td>
                                            <td>${booking.quantitySacks} sacks</td>
                                            <td><span class="status-badge status-${booking.status.lowercase()}">${booking.status}</span></td>
                                            <td>${booking.startDate}</td>
                                            <td><strong>₹${booking.priceTotal ?: "N/A"}</strong></td>
                                            <td>
                                                <button class="btn btn-small btn-primary view-btn" data-id="${booking.id}">View</button>
                                                ${if (booking.status == "PENDING" || booking.status == "CONFIRMED") {
                                                    """<button class="btn btn-small btn-danger cancel-btn" data-id="${booking.id}">Cancel</button>"""
                                                } else ""}
                                            </td>
                                        </tr>
                                        """.trimIndent()
                                    }}
                                </tbody>
                            </table>
                        </div>
                    """.trimIndent()
                    
                    // Add event listeners
                    bookings.forEach { booking ->
                        container.querySelector(".view-btn[data-id='${booking.id}']")?.addEventListener("click", { _: Event ->
                            router.navigate("/bookings/${booking.id}")
                        })
                        container.querySelector(".cancel-btn[data-id='${booking.id}']")?.addEventListener("click", { _: Event ->
                            val scope = MainScope()
                            scope.launch {
                                val apiService = ApiServiceFactory.create()
                                val cancelResponse = apiService.cancelBooking(booking.id)
                                if (cancelResponse.success) {
                                    loadBookings(currentPage)
                                } else {
                                    alert("Failed to cancel booking: ${cancelResponse.error}")
                                }
                            }
                        })
                    }
                }
                
                // Pagination
                val total = response.data!!.total
                val totalPages = (total + limit - 1) / limit
                val paginationDiv = container.querySelector("#pagination") as HTMLElement
                
                if (totalPages > 1) {
                    var paginationHtml = "<div class='pagination-controls'>"
                    if (page > 1) {
                        paginationHtml += "<button class='btn btn-small' id='prev-page'>Previous</button>"
                    }
                    paginationHtml += "<span>Page $page of $totalPages</span>"
                    if (page < totalPages) {
                        paginationHtml += "<button class='btn btn-small' id='next-page'>Next</button>"
                    }
                    paginationHtml += "</div>"
                    paginationDiv.innerHTML = paginationHtml
                    
                    if (page > 1) {
                        paginationDiv.querySelector("#prev-page")?.addEventListener("click", { _: Event ->
                            currentPage = page - 1
                            loadBookings(currentPage)
                        })
                    }
                    if (page < totalPages) {
                        paginationDiv.querySelector("#next-page")?.addEventListener("click", { _: Event ->
                            currentPage = page + 1
                            loadBookings(currentPage)
                        })
                    }
                } else {
                    paginationDiv.innerHTML = ""
                }
            } else {
                listDiv.innerHTML = "<p class='error'>Error loading bookings: ${response.error}</p>"
            }
        }
    }
    
    container.querySelector("#apply-filters-btn")?.addEventListener("click", { _: Event ->
        currentPage = 1
        loadBookings(currentPage)
    })
    
    loadBookings(currentPage)
    
    return container
}

fun renderBookingDetails(router: Router, bookingId: String): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "booking-details-container"
    
    container.innerHTML = """
        <div class="page-header">
            <h1>Booking Details</h1>
            <button id="back-btn" class="btn btn-secondary">Back to List</button>
        </div>
        
        <div id="booking-details">
            <p>Loading booking details...</p>
        </div>
        
        <div id="booking-history">
            <h2>History</h2>
            <div id="history-list">Loading...</div>
        </div>
    """.trimIndent()
    
    val scope = MainScope()
    scope.launch {
        val apiService = ApiServiceFactory.create()
        
        // Load booking details
        val bookingResponse = apiService.getBookingById(bookingId)
        if (bookingResponse.success && bookingResponse.data != null) {
            val booking = bookingResponse.data!!
            val detailsDiv = container.querySelector("#booking-details") as HTMLElement
            detailsDiv.innerHTML = """
                <div class="detail-card">
                    <h2>Booking #${booking.id.substring(0, 8)}</h2>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <strong>Farmer:</strong> ${booking.farmerName ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Facility:</strong> ${booking.facilityName ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Crop Type:</strong> ${booking.cropType}
                        </div>
                        <div class="detail-item">
                            <strong>Quantity:</strong> ${booking.quantitySacks} sacks
                        </div>
                        <div class="detail-item">
                            <strong>Status:</strong> <span class="status-badge status-${booking.status.lowercase()}">${booking.status}</span>
                        </div>
                        <div class="detail-item">
                            <strong>Start Date:</strong> ${booking.startDate}
                        </div>
                        <div class="detail-item">
                            <strong>End Date:</strong> ${booking.endDate ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Price per Sack:</strong> ₹${booking.pricePerSack ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Total Price:</strong> ₹${booking.priceTotal ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Notes:</strong> ${booking.notes ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Created At:</strong> ${booking.createdAt ?: "N/A"}
                        </div>
                    </div>
                    ${if (booking.status == "PENDING" || booking.status == "CONFIRMED") {
                        """
                        <div class="card-actions">
                            <button id="cancel-btn" class="btn btn-danger">Cancel Booking</button>
                        </div>
                        """.trimIndent()
                    } else ""}
                </div>
            """.trimIndent()
            
            if (booking.status == "PENDING" || booking.status == "CONFIRMED") {
                container.querySelector("#cancel-btn")?.addEventListener("click", { _: Event ->
                    val scope = MainScope()
                    scope.launch {
                        val apiService = ApiServiceFactory.create()
                        val cancelResponse = apiService.cancelBooking(bookingId)
                        if (cancelResponse.success) {
                            router.navigate("/bookings")
                        } else {
                            alert("Failed to cancel booking: ${cancelResponse.error}")
                        }
                    }
                })
            }
        }
        
        // Load history
        val historyResponse = apiService.getBookingHistory(bookingId)
        if (historyResponse.success && historyResponse.data != null) {
            val history = historyResponse.data!!
            val historyDiv = container.querySelector("#history-list") as HTMLElement
            if (history.isEmpty()) {
                historyDiv.innerHTML = "<p>No history available.</p>"
            } else {
                historyDiv.innerHTML = history.joinToString("") { item ->
                    """
                    <div class="history-item">
                        <strong>${item.action}</strong>
                        ${if (item.oldStatus != null && item.newStatus != null) {
                            " - Status changed from ${item.oldStatus} to ${item.newStatus}"
                        } else ""}
                        <br/>Changed at: ${item.changedAt} by: ${item.changedBy}
                    </div>
                    """.trimIndent()
                }
            }
        }
    }
    
    container.querySelector("#back-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/bookings")
    })
    
    return container
}

