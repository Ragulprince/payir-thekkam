package pages.admin

import models.Facility
import org.w3c.dom.*
import org.w3c.dom.events.Event
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import services.ApiServiceFactory
import services.AuthService
import utils.Router
import utils.asHTMLInputElement
import utils.asHTMLFormElement

fun renderFacilitiesPage(router: Router, facilityId: String? = null): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "facilities-container"
    
    if (!AuthService.isAuthenticated() || !AuthService.isAdmin()) {
        router.navigate("/login")
        return container
    }
    
    if (facilityId == "new") {
        return renderFacilityForm(router, null)
    }
    
    if (facilityId != null && facilityId != "new") {
        return renderFacilityDetails(router, facilityId)
    }
    
    container.innerHTML = """
        <div class="page-header">
            <h1>Facilities Management</h1>
            <button id="add-facility-btn" class="btn btn-primary">Add New Facility</button>
        </div>
        
        <div class="filters">
            <select id="district-filter">
                <option value="">All Districts</option>
            </select>
            <select id="type-filter">
                <option value="">All Types</option>
                <option value="GOVERNMENT">Government</option>
                <option value="PRIVATE_MILL">Private Mill</option>
                <option value="COMMUNITY">Community</option>
            </select>
            <button id="apply-filters-btn" class="btn btn-secondary">Apply Filters</button>
        </div>
        
        <div id="facilities-list" class="facilities-list">
            <p>Loading facilities...</p>
        </div>
        
        <div id="pagination" class="pagination"></div>
    """.trimIndent()
    
    var currentPage = 1
    val limit = 10
    
    fun loadFacilities(page: Int = 1) {
        val scope = MainScope()
        scope.launch {
            val districtFilter = container.querySelector("#district-filter")?.asHTMLInputElement()?.value ?: ""
            val typeFilter = container.querySelector("#type-filter")?.asHTMLInputElement()?.value ?: ""
            
            val apiService = ApiServiceFactory.create()
            val response = apiService.getFacilities(
                page = page,
                limit = limit,
                district = if (districtFilter.isEmpty()) null else districtFilter,
                type = if (typeFilter.isEmpty()) null else typeFilter
            )
            
            val listDiv = container.querySelector("#facilities-list") as HTMLElement
            
            if (response.success && response.data != null) {
                val facilities = response.data!!.facilities
                
                if (facilities.isEmpty()) {
                    listDiv.innerHTML = "<div style='text-align: center; padding: 3rem; color: var(--text-secondary);'><p style='font-size: 1.2rem;'>No facilities found.</p></div>"
                } else {
                    listDiv.innerHTML = """
                        <div class="data-table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Facility Name</th>
                                        <th>Type</th>
                                        <th>Location</th>
                                        <th>Capacity</th>
                                        <th>Available</th>
                                        <th>Price/Sack</th>
                                        <th>Status</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    ${facilities.joinToString("") { facility ->
                                        val capacityPercent = if (facility.totalCapacitySacks > 0) {
                                            (facility.availableCapacitySacks.toDouble() / facility.totalCapacitySacks.toDouble() * 100).toInt()
                                        } else 0
                                        val statusClass = if (facility.isActive) "status-confirmed" else "status-cancelled"
                                        val statusText = if (facility.isActive) "Active" else "Inactive"
                                        """
                                        <tr data-id="${facility.id}">
                                            <td><strong>${facility.name}</strong></td>
                                            <td>${facility.type}</td>
                                            <td>${facility.district}, ${facility.taluk}</td>
                                            <td>${facility.totalCapacitySacks} sacks</td>
                                            <td>
                                                <strong>${facility.availableCapacitySacks}</strong>
                                                <small style="color: var(--text-secondary);">(${capacityPercent}%)</small>
                                            </td>
                                            <td><strong>₹${facility.pricePerSack ?: "N/A"}</strong></td>
                                            <td><span class="status-badge ${statusClass}">${statusText}</span></td>
                                            <td>
                                                <button class="btn btn-small btn-primary view-btn" data-id="${facility.id}">View</button>
                                                <button class="btn btn-small btn-secondary edit-btn" data-id="${facility.id}">Edit</button>
                                            </td>
                                        </tr>
                                        """.trimIndent()
                                    }}
                                </tbody>
                            </table>
                        </div>
                    """.trimIndent()
                    
                    // Add event listeners
                    facilities.forEach { facility ->
                        container.querySelector(".view-btn[data-id='${facility.id}']")?.addEventListener("click", { _: Event ->
                            router.navigate("/facilities/${facility.id}")
                        })
                        container.querySelector(".edit-btn[data-id='${facility.id}']")?.addEventListener("click", { _: Event ->
                            router.navigate("/facilities/${facility.id}/edit")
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
                            loadFacilities(currentPage)
                        })
                    }
                    if (page < totalPages) {
                        paginationDiv.querySelector("#next-page")?.addEventListener("click", { _: Event ->
                            currentPage = page + 1
                            loadFacilities(currentPage)
                        })
                    }
                } else {
                    paginationDiv.innerHTML = ""
                }
            } else {
                listDiv.innerHTML = "<p class='error'>Error loading facilities: ${response.error}</p>"
            }
        }
    }
    
    container.querySelector("#add-facility-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/facilities/new")
    })
    
    container.querySelector("#apply-filters-btn")?.addEventListener("click", { _: Event ->
        currentPage = 1
        loadFacilities(currentPage)
    })
    
    loadFacilities(currentPage)
    
    return container
}

fun renderFacilityForm(router: Router, facility: Facility?): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "facility-form-container"
    
    val isEdit = facility != null
    
    container.innerHTML = """
        <div class="page-header">
            <h1>${if (isEdit) "Edit Facility" else "Add New Facility"}</h1>
            <button id="back-btn" class="btn btn-secondary">Back to List</button>
        </div>
        
        <form id="facility-form" class="form">
            <div class="form-group">
                <label for="name">Facility Name *</label>
                <input type="text" id="name" name="name" value="${facility?.name ?: ""}" required />
            </div>
            
            <div class="form-group">
                <label for="type">Type *</label>
                <select id="type" name="type" required>
                    <option value="">Select Type</option>
                    <option value="GOVERNMENT" ${if (facility?.type == "GOVERNMENT") "selected" else ""}>Government</option>
                    <option value="PRIVATE_MILL" ${if (facility?.type == "PRIVATE_MILL") "selected" else ""}>Private Mill</option>
                    <option value="COMMUNITY" ${if (facility?.type == "COMMUNITY") "selected" else ""}>Community</option>
                </select>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="district">District *</label>
                    <input type="text" id="district" name="district" value="${facility?.district ?: ""}" required />
                </div>
                
                <div class="form-group">
                    <label for="taluk">Taluk *</label>
                    <input type="text" id="taluk" name="taluk" value="${facility?.taluk ?: ""}" required />
                </div>
                
                <div class="form-group">
                    <label for="village">Village *</label>
                    <input type="text" id="village" name="village" value="${facility?.village ?: ""}" required />
                </div>
            </div>
            
            <div class="form-group">
                <label for="address">Address</label>
                <textarea id="address" name="address">${facility?.address ?: ""}</textarea>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="total-capacity">Total Capacity (sacks) *</label>
                    <input type="number" id="total-capacity" name="total-capacity" value="${facility?.totalCapacitySacks ?: ""}" required />
                </div>
                
                <div class="form-group">
                    <label for="available-capacity">Available Capacity (sacks) *</label>
                    <input type="number" id="available-capacity" name="available-capacity" value="${facility?.availableCapacitySacks ?: ""}" required />
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="price-per-sack">Price per Sack (₹)</label>
                    <input type="number" step="0.01" id="price-per-sack" name="price-per-sack" value="${facility?.pricePerSack ?: ""}" />
                </div>
                
                <div class="form-group">
                    <label for="owner-type">Owner Type</label>
                    <input type="text" id="owner-type" name="owner-type" value="${facility?.ownerType ?: ""}" />
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="contact-name">Contact Name</label>
                    <input type="text" id="contact-name" name="contact-name" value="${facility?.contactName ?: ""}" />
                </div>
                
                <div class="form-group">
                    <label for="contact-phone">Contact Phone</label>
                    <input type="tel" id="contact-phone" name="contact-phone" value="${facility?.contactPhone ?: ""}" />
                </div>
            </div>
            
            <div id="form-error" class="error-message" style="display: none;"></div>
            
            <div class="form-actions">
                <button type="submit" class="btn btn-primary">${if (isEdit) "Update" else "Create"} Facility</button>
                <button type="button" id="cancel-btn" class="btn btn-secondary">Cancel</button>
            </div>
        </form>
    """.trimIndent()
    
    container.querySelector("#back-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/facilities")
    })
    
    container.querySelector("#cancel-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/facilities")
    })
    
    val form = container.querySelector("#facility-form")?.asHTMLFormElement()
    form?.addEventListener("submit", { event: Event ->
        event.preventDefault()
        
        val scope = MainScope()
        scope.launch {
            val apiService = ApiServiceFactory.create()
            val errorDiv = container.querySelector("#form-error") as HTMLElement
            
            val newFacility = Facility(
                id = facility?.id ?: "",
                name = container.querySelector("#name")?.asHTMLInputElement()?.value ?: "",
                type = container.querySelector("#type")?.asHTMLInputElement()?.value ?: "",
                district = container.querySelector("#district")?.asHTMLInputElement()?.value ?: "",
                taluk = container.querySelector("#taluk")?.asHTMLInputElement()?.value ?: "",
                village = container.querySelector("#village")?.asHTMLInputElement()?.value ?: "",
                address = container.querySelector("#address")?.asHTMLInputElement()?.value ?: "",
                totalCapacitySacks = container.querySelector("#total-capacity")?.asHTMLInputElement()?.value?.toInt() ?: 0,
                availableCapacitySacks = container.querySelector("#available-capacity")?.asHTMLInputElement()?.value?.toInt() ?: 0,
                pricePerSack = container.querySelector("#price-per-sack")?.asHTMLInputElement()?.value?.toDoubleOrNull(),
                contactName = container.querySelector("#contact-name")?.asHTMLInputElement()?.value?.ifEmpty { null },
                contactPhone = container.querySelector("#contact-phone")?.asHTMLInputElement()?.value?.ifEmpty { null },
                ownerType = container.querySelector("#owner-type")?.asHTMLInputElement()?.value?.ifEmpty { null },
                isActive = facility?.isActive ?: true
            )
            
            val response = if (isEdit) {
                apiService.updateFacility(facility!!.id, newFacility)
            } else {
                apiService.createFacility(newFacility)
            }
            
            if (response.success) {
                router.navigate("/facilities")
            } else {
                errorDiv.textContent = response.error ?: "Failed to ${if (isEdit) "update" else "create"} facility"
                errorDiv.style.display = "block"
            }
        }
    })
    
    return container
}

fun renderFacilityDetails(router: Router, facilityId: String): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "facility-details-container"
    
    container.innerHTML = """
        <div class="page-header">
            <h1>Facility Details</h1>
            <button id="back-btn" class="btn btn-secondary">Back to List</button>
        </div>
        
        <div id="facility-details">
            <p>Loading facility details...</p>
        </div>
        
        <div id="facility-history">
            <h2>History</h2>
            <div id="history-list">Loading...</div>
        </div>
    """.trimIndent()
    
    val scope = MainScope()
    scope.launch {
        val apiService = ApiServiceFactory.create()
        
        // Load facility details
        val facilityResponse = apiService.getFacilityById(facilityId)
        if (facilityResponse.success && facilityResponse.data != null) {
            val facility = facilityResponse.data!!
            val detailsDiv = container.querySelector("#facility-details") as HTMLElement
            detailsDiv.innerHTML = """
                <div class="detail-card">
                    <h2>${facility.name}</h2>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <strong>Type:</strong> ${facility.type}
                        </div>
                        <div class="detail-item">
                            <strong>Location:</strong> ${facility.district}, ${facility.taluk}, ${facility.village}
                        </div>
                        <div class="detail-item">
                            <strong>Address:</strong> ${facility.address ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Total Capacity:</strong> ${facility.totalCapacitySacks} sacks
                        </div>
                        <div class="detail-item">
                            <strong>Available Capacity:</strong> ${facility.availableCapacitySacks} sacks
                        </div>
                        <div class="detail-item">
                            <strong>Price per Sack:</strong> ₹${facility.pricePerSack ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Contact Name:</strong> ${facility.contactName ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Contact Phone:</strong> ${facility.contactPhone ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Status:</strong> ${if (facility.isActive) "Active" else "Inactive"}
                        </div>
                    </div>
                    <div class="card-actions">
                        <button id="edit-btn" class="btn btn-primary">Edit Facility</button>
                    </div>
                </div>
            """.trimIndent()
            
            container.querySelector("#edit-btn")?.addEventListener("click", { _: Event ->
                router.navigate("/facilities/$facilityId/edit")
            })
        }
        
        // Load history
        val historyResponse = apiService.getFacilityHistory(facilityId)
        if (historyResponse.success && historyResponse.data != null) {
            val history = historyResponse.data!!
            val historyDiv = container.querySelector("#history-list") as HTMLElement
            if (history.isEmpty()) {
                historyDiv.innerHTML = "<p>No history available.</p>"
            } else {
                historyDiv.innerHTML = history.joinToString("") { item ->
                    """
                    <div class="history-item">
                        <strong>${item.action}</strong> - ${item.changedAt}
                        <br/>Changed by: ${item.changedBy}
                    </div>
                    """.trimIndent()
                }
            }
        }
    }
    
    container.querySelector("#back-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/facilities")
    })
    
    return container
}

