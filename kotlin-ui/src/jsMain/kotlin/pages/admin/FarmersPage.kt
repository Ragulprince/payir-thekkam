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
import utils.prompt
import utils.asHTMLInputElement

fun renderFarmersPage(router: Router, farmerId: String? = null, view: String = "all"): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "farmers-container"
    
    if (!AuthService.isAuthenticated()) {
        router.navigate("/login")
        return container
    }
    
    val isAgriDept = AuthService.isAgriDept()
    val isAdmin = AuthService.isAdmin()
    
    if (farmerId != null) {
        return renderFarmerDetails(router, farmerId)
    }
    
    if (view == "pending" && !isAgriDept && !isAdmin) {
        router.navigate("/farmers")
        return container
    }
    
    container.innerHTML = """
        <div class="page-header">
            <h1>${if (view == "pending") "Pending Farmer Approvals" else "Farmers Management"}</h1>
            ${if (view == "pending" && isAgriDept) {
                """
                <div class="tabs">
                    <button class="tab-btn active" id="tab-pending">Pending Approvals</button>
                    <button class="tab-btn" id="tab-documents">Pending Documents</button>
                </div>
                """.trimIndent()
            } else ""}
        </div>
        
        ${if (view != "pending") {
            """
            <div class="filters">
                <select id="status-filter">
                    <option value="">All Status</option>
                    <option value="PENDING">Pending</option>
                    <option value="APPROVED">Approved</option>
                    <option value="REJECTED">Rejected</option>
                </select>
                <button id="apply-filters-btn" class="btn btn-secondary">Apply Filters</button>
            </div>
            """.trimIndent()
        } else ""}
        
        <div id="farmers-list" class="farmers-list">
            <p>Loading farmers...</p>
        </div>
        
        <div id="pagination" class="pagination"></div>
    """.trimIndent()
    
    var currentPage = 1
    val limit = 10
    
    fun loadFarmers(page: Int = 1) {
        val scope = MainScope()
        scope.launch {
            val apiService = ApiServiceFactory.create()
            val response = if (view == "pending") {
                apiService.getPendingFarmers()
            } else {
                val statusFilter = container.querySelector("#status-filter")?.asHTMLInputElement()?.value ?: ""
                apiService.getFarmers(
                    page = page,
                    limit = limit,
                    status = if (statusFilter.isEmpty()) null else statusFilter
                )
            }
            
            val listDiv = container.querySelector("#farmers-list") as HTMLElement
            
            if (response.success && response.data != null) {
                val farmers = if (view == "pending") {
                    (response.data!! as List<*>).map { it as models.Farmer }
                } else {
                    (response.data!! as models.FarmerListResponse).farmers
                }
                
                if (farmers.isEmpty()) {
                    listDiv.innerHTML = "<div style='text-align: center; padding: 3rem; color: var(--text-secondary);'><p style='font-size: 1.2rem;'>No ${if (view == "pending") "pending " else ""}farmers found.</p></div>"
                } else {
                    val farmerList = if (view == "pending") {
                        farmers as List<models.Farmer>
                    } else {
                        (response.data!! as models.FarmerListResponse).farmers
                    }
                    listDiv.innerHTML = """
                        <div class="data-table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Name</th>
                                        <th>Aadhaar</th>
                                        <th>Location</th>
                                        <th>Address</th>
                                        <th>Status</th>
                                        <th>Verified By</th>
                                        ${if (view == "pending") "<th>Verification</th>" else ""}
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    ${farmerList.joinToString("") { farmer ->
                                        """
                                        <tr data-id="${farmer.id}">
                                            <td><strong>${farmer.name}</strong></td>
                                            <td>${farmer.aadhaarNumber ?: "N/A"}</td>
                                            <td>${farmer.district}, ${farmer.taluk}, ${farmer.village}</td>
                                            <td>${farmer.address ?: "N/A"}</td>
                                            <td><span class="status-badge status-${farmer.verificationStatus.lowercase()}">${farmer.verificationStatus}</span></td>
                                            <td>${farmer.verifiedBy ?: "N/A"}</td>
                                            ${if (view == "pending" && (isAgriDept || isAdmin)) {
                                                """
                                                <td>
                                                    <button class="btn btn-small btn-success approve-btn" data-id="${farmer.id}">Approve</button>
                                                    <button class="btn btn-small btn-danger reject-btn" data-id="${farmer.id}">Reject</button>
                                                </td>
                                                """.trimIndent()
                                            } else if (view != "pending") {
                                                "<td><button class=\"btn btn-small btn-primary view-btn\" data-id=\"${farmer.id}\">View</button></td>"
                                            } else {
                                                "<td><button class=\"btn btn-small btn-primary view-btn\" data-id=\"${farmer.id}\">View</button></td>"
                                            }}
                                        </tr>
                                        """.trimIndent()
                                    }}
                                </tbody>
                            </table>
                        </div>
                    """.trimIndent()
                    
                    // Add event listeners
                    farmerList.forEach { farmer ->
                        container.querySelector(".view-btn[data-id='${farmer.id}']")?.addEventListener("click", { _: Event ->
                            router.navigate("/farmers/${farmer.id}")
                        })
                        
                        if (view == "pending" && (isAgriDept || isAdmin)) {
                            container.querySelector(".approve-btn[data-id='${farmer.id}']")?.addEventListener("click", { _: Event ->
                                val scope = MainScope()
                                scope.launch {
                                    val apiService = ApiServiceFactory.create()
                                    val approveResponse = apiService.approveFarmer(farmer.id, models.FarmerApprovalRequest())
                                    if (approveResponse.success) {
                                        loadFarmers(currentPage)
                                    } else {
                                        alert("Failed to approve farmer: ${approveResponse.error ?: "Unknown error"}")
                                    }
                                }
                            })
                            
                            container.querySelector(".reject-btn[data-id='${farmer.id}']")?.addEventListener("click", { _: Event ->
                                val reason = prompt("Enter rejection reason:", "")
                                if (reason != null && reason.isNotEmpty()) {
                                    val scope = MainScope()
                                    scope.launch {
                                        val apiService = ApiServiceFactory.create()
                                        val rejectResponse = apiService.rejectFarmer(farmer.id, models.FarmerApprovalRequest(rejectionReason = reason))
                                        if (rejectResponse.success) {
                                            loadFarmers(currentPage)
                                        } else {
                                            alert("Failed to reject farmer: ${rejectResponse.error ?: "Unknown error"}")
                                        }
                                    }
                                }
                            })
                        }
                    }
                }
                
                // Pagination (only for non-pending view)
                if (view != "pending") {
                    val total = (response.data!! as models.FarmerListResponse).total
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
                            loadFarmers(currentPage)
                        })
                    }
                    if (page < totalPages) {
                        paginationDiv.querySelector("#next-page")?.addEventListener("click", { _: Event ->
                            currentPage = page + 1
                            loadFarmers(currentPage)
                        })
                    }
                    } else {
                        paginationDiv.innerHTML = ""
                    }
                }
            } else {
                listDiv.innerHTML = "<p class='error'>Error loading farmers: ${response.error}</p>"
            }
        }
    }
    
    if (view != "pending") {
        container.querySelector("#apply-filters-btn")?.addEventListener("click", { _: Event ->
            currentPage = 1
            loadFarmers(currentPage)
        })
    }
    
    // Tab switching for agri dept
    if (view == "pending" && isAgriDept) {
        container.querySelector("#tab-documents")?.addEventListener("click", { _: Event ->
            router.navigate("/documents/pending")
        })
    }
    
    loadFarmers(currentPage)
    
    return container
}

fun renderFarmerDetails(router: Router, farmerId: String): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "farmer-details-container"
    
    container.innerHTML = """
        <div class="page-header">
            <h1>Farmer Details</h1>
            <button id="back-btn" class="btn btn-secondary">Back to List</button>
        </div>
        
        <div id="farmer-details">
            <p>Loading farmer details...</p>
        </div>
        
        <div id="crop-plantings">
            <h2>Crop Plantings</h2>
            <div id="plantings-list">Loading...</div>
        </div>
    """.trimIndent()
    
    val scope = MainScope()
    scope.launch {
        val apiService = ApiServiceFactory.create()
        
        // Load farmer details
        val farmerResponse = apiService.getFarmerById(farmerId)
        if (farmerResponse.success && farmerResponse.data != null) {
            val farmer = farmerResponse.data!!
            val detailsDiv = container.querySelector("#farmer-details") as HTMLElement
            detailsDiv.innerHTML = """
                <div class="detail-card">
                    <h2>${farmer.name}</h2>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <strong>Aadhaar Number:</strong> ${farmer.aadhaarNumber ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Location:</strong> ${farmer.district}, ${farmer.taluk}, ${farmer.village}
                        </div>
                        <div class="detail-item">
                            <strong>Address:</strong> ${farmer.address ?: "N/A"}
                        </div>
                        <div class="detail-item">
                            <strong>Verification Status:</strong> <span class="status-badge status-${farmer.verificationStatus.lowercase()}">${farmer.verificationStatus}</span>
                        </div>
                        ${if (farmer.verifiedBy != null) {
                            """
                            <div class="detail-item">
                                <strong>Verified By:</strong> ${farmer.verifiedBy}
                            </div>
                            <div class="detail-item">
                                <strong>Verified At:</strong> ${farmer.verifiedAt ?: "N/A"}
                            </div>
                            """.trimIndent()
                        } else ""}
                        ${if (farmer.rejectionReason != null) {
                            """
                            <div class="detail-item">
                                <strong>Rejection Reason:</strong> ${farmer.rejectionReason}
                            </div>
                            """.trimIndent()
                        } else ""}
                    </div>
                    ${if (farmer.verificationStatus == "PENDING" && (AuthService.isAgriDept() || AuthService.isAdmin())) {
                        """
                        <div class="card-actions">
                            <button id="approve-btn" class="btn btn-success">Approve</button>
                            <button id="reject-btn" class="btn btn-danger">Reject</button>
                        </div>
                        """.trimIndent()
                    } else ""}
                </div>
            """.trimIndent()
            
            if (farmer.verificationStatus == "PENDING") {
                container.querySelector("#approve-btn")?.addEventListener("click", { _: Event ->
                    val scope = MainScope()
                    scope.launch {
                        val apiService = ApiServiceFactory.create()
                        val approveResponse = apiService.approveFarmer(farmerId, models.FarmerApprovalRequest())
                        if (approveResponse.success) {
                            router.navigate("/farmers")
                        } else {
                            alert("Failed to approve farmer: ${approveResponse.error ?: "Unknown error"}")
                        }
                    }
                })
                
                container.querySelector("#reject-btn")?.addEventListener("click", { _: Event ->
                    val reason = prompt("Enter rejection reason:", "")
                    if (reason != null && reason.isNotEmpty()) {
                        val scope = MainScope()
                        scope.launch {
                            val apiService = ApiServiceFactory.create()
                            val rejectResponse = apiService.rejectFarmer(farmerId, models.FarmerApprovalRequest(rejectionReason = reason))
                            if (rejectResponse.success) {
                                router.navigate("/farmers")
                            } else {
                                alert("Failed to reject farmer: ${rejectResponse.error ?: "Unknown error"}")
                            }
                        }
                    }
                })
            }
        }
        
        // Load crop plantings
        val plantingsResponse = apiService.getFarmerCropPlantings(farmerId)
        if (plantingsResponse.success && plantingsResponse.data != null) {
            val plantings = plantingsResponse.data!!
            val plantingsDiv = container.querySelector("#plantings-list") as HTMLElement
            if (plantings.isEmpty()) {
                plantingsDiv.innerHTML = "<p>No crop plantings found.</p>"
            } else {
                plantingsDiv.innerHTML = plantings.joinToString("") { planting ->
                    """
                    <div class="planting-card">
                        <h3>${planting.cropType} - ${planting.season} ${planting.year}</h3>
                        <p><strong>Area:</strong> ${planting.areaMeasurement} ${planting.measurementUnit}</p>
                        <p><strong>Location:</strong> ${planting.district}, ${planting.taluk}, ${planting.village}</p>
                        <p><strong>Status:</strong> ${planting.status}</p>
                        ${if (planting.expectedHarvestDate != null) {
                            "<p><strong>Expected Harvest:</strong> ${planting.expectedHarvestDate}</p>"
                        } else ""}
                    </div>
                    """.trimIndent()
                }
            }
        }
    }
    
    container.querySelector("#back-btn")?.addEventListener("click", { _: Event ->
        router.navigate("/farmers")
    })
    
    return container
}

