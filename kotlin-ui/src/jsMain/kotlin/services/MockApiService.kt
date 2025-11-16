package services

import models.*
import kotlinx.coroutines.delay

/**
 * Mock API Service - returns realistic mock data
 * Simulates network delay for realistic behavior
 */
class MockApiService : ApiServiceInterface {
    
    private val mockDelay = 300L // milliseconds
    
    // Mock data storage (in-memory)
    private val mockUsers = mutableListOf<User>()
    private val mockFarmers = mutableListOf<Farmer>()
    private val mockFacilities = mutableListOf<Facility>()
    private val mockBookings = mutableListOf<Booking>()
    private val mockStorageRecords = mutableListOf<StorageRecord>()
    
    init {
        initializeMockData()
    }
    
    private fun initializeMockData() {
        // Initialize with sample data
        mockFacilities.addAll(listOf(
            Facility(
                id = "f1",
                name = "Government Storage Unit - Coimbatore",
                type = "GOVERNMENT",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Kinathukadavu",
                address = "123 Storage Complex, Coimbatore",
                totalCapacitySacks = 10000,
                availableCapacitySacks = 7500,
                pricePerSack = 50.0,
                contactName = "Raj Kumar",
                contactPhone = "+91-9876543210",
                ownerType = "Government",
                isActive = true
            ),
            Facility(
                id = "f2",
                name = "Private Mill Storage - Pollachi",
                type = "PRIVATE_MILL",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Udumalpet",
                address = "456 Mill Road, Pollachi",
                totalCapacitySacks = 5000,
                availableCapacitySacks = 3200,
                pricePerSack = 75.0,
                contactName = "Suresh Kumar",
                contactPhone = "+91-9876543211",
                ownerType = "Private",
                isActive = true
            ),
            Facility(
                id = "f3",
                name = "Community Storage - Kinathukadavu",
                type = "COMMUNITY",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Kinathukadavu",
                address = "789 Village Center",
                totalCapacitySacks = 3000,
                availableCapacitySacks = 1500,
                pricePerSack = 40.0,
                contactName = "Village Head",
                contactPhone = "+91-9876543212",
                ownerType = "Community",
                isActive = true
            )
        ))
        
        mockFarmers.addAll(listOf(
            Farmer(
                id = "farmer1",
                userId = "u1",
                name = "Ravi Kumar",
                aadhaarNumber = "1234-5678-9012",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Kinathukadavu",
                address = "123 Farmer Street",
                verificationStatus = "PENDING",
                verifiedBy = null,
                verifiedAt = null,
                rejectionReason = null
            ),
            Farmer(
                id = "farmer2",
                userId = "u2",
                name = "Mohan Reddy",
                aadhaarNumber = "2345-6789-0123",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Udumalpet",
                address = "456 Farm Road",
                verificationStatus = "APPROVED",
                verifiedBy = "agri1",
                verifiedAt = "2025-01-15T10:30:00Z",
                rejectionReason = null
            ),
            Farmer(
                id = "farmer3",
                userId = "u3",
                name = "Suresh Naidu",
                aadhaarNumber = "3456-7890-1234",
                district = "Coimbatore",
                taluk = "Valparai",
                village = "Valparai",
                address = "789 Hillside Farm",
                verificationStatus = "REJECTED",
                verifiedBy = "agri1",
                verifiedAt = "2025-01-10T14:20:00Z",
                rejectionReason = "Incomplete documentation"
            )
        ))
        
        mockBookings.addAll(listOf(
            Booking(
                id = "b1",
                farmerId = "farmer2",
                farmerName = "Mohan Reddy",
                facilityId = "f1",
                facilityName = "Government Storage Unit - Coimbatore",
                cropType = "PADDY",
                quantitySacks = 200,
                status = "CONFIRMED",
                pricePerSack = 50.0,
                priceTotal = 10000.0,
                startDate = "2025-02-01",
                endDate = "2025-03-01",
                notes = "First harvest",
                createdAt = "2025-01-20T09:00:00Z"
            ),
            Booking(
                id = "b2",
                farmerId = "farmer2",
                farmerName = "Mohan Reddy",
                facilityId = "f2",
                facilityName = "Private Mill Storage - Pollachi",
                cropType = "WHEAT",
                quantitySacks = 150,
                status = "PENDING",
                pricePerSack = 75.0,
                priceTotal = 11250.0,
                startDate = "2025-02-15",
                endDate = null,
                notes = null,
                createdAt = "2025-01-25T11:00:00Z"
            )
        ))
    }
    
    override suspend fun login(username: String, password: String): ApiResponse<LoginResponse> {
        delay(mockDelay)
        return if (username == "admin" && password == "admin123") {
            ApiResponse(
                success = true,
                data = LoginResponse(
                    userId = "admin1",
                    username = "admin",
                    role = "ADMIN",
                    token = "mock-token-${kotlin.js.Date.now().toLong()}"
                )
            )
        } else if (username == "agri" && password == "agri123") {
            ApiResponse(
                success = true,
                data = LoginResponse(
                    userId = "agri1",
                    username = "agri",
                    role = "AGRI_DEPT",
                    token = "mock-token-${kotlin.js.Date.now().toLong()}"
                )
            )
        } else {
            ApiResponse(
                success = false,
                error = "Invalid username or password"
            )
        }
    }
    
    override suspend fun logout(): ApiResponse<Unit> {
        delay(mockDelay)
        return ApiResponse(success = true, data = Unit)
    }
    
    override suspend fun getFarmers(page: Int, limit: Int, status: String?): ApiResponse<FarmerListResponse> {
        delay(mockDelay)
        var filtered = mockFarmers
        if (status != null) {
            filtered = mockFarmers.filter { it.verificationStatus == status }.toMutableList()
        }
        val start = (page - 1) * limit
        val end = minOf(start + limit, filtered.size)
        val paginated = filtered.slice(start until end)
        
        return ApiResponse(
            success = true,
            data = FarmerListResponse(
                farmers = paginated,
                total = filtered.size
            )
        )
    }
    
    override suspend fun getFarmerById(id: String): ApiResponse<Farmer> {
        delay(mockDelay)
        val farmer = mockFarmers.find { it.id == id }
        return if (farmer != null) {
            ApiResponse(success = true, data = farmer)
        } else {
            ApiResponse(success = false, error = "Farmer not found")
        }
    }
    
    override suspend fun getFarmerCropPlantings(farmerId: String): ApiResponse<List<CropPlanting>> {
        delay(mockDelay)
        val plantings = listOf(
            CropPlanting(
                id = "cp1",
                farmerId = farmerId,
                cropType = "PADDY",
                season = "KHARIF",
                year = 2024,
                areaMeasurement = 5.5,
                measurementUnit = "ACRES",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Kinathukadavu",
                plotDetails = "Plot A-12",
                plantingDate = "2024-06-15",
                expectedHarvestDate = "2024-10-20",
                status = "HARVESTED"
            ),
            CropPlanting(
                id = "cp2",
                farmerId = farmerId,
                cropType = "WHEAT",
                season = "RABI",
                year = 2024,
                areaMeasurement = 3.0,
                measurementUnit = "ACRES",
                district = "Coimbatore",
                taluk = "Pollachi",
                village = "Kinathukadavu",
                plotDetails = "Plot B-8",
                plantingDate = "2024-11-01",
                expectedHarvestDate = "2025-03-15",
                status = "GROWING"
            )
        )
        return ApiResponse(success = true, data = plantings)
    }
    
    override suspend fun getPendingFarmers(): ApiResponse<List<Farmer>> {
        delay(mockDelay)
        val pending = mockFarmers.filter { it.verificationStatus == "PENDING" }
        return ApiResponse(success = true, data = pending)
    }
    
    override suspend fun approveFarmer(farmerId: String, request: FarmerApprovalRequest): ApiResponse<Farmer> {
        delay(mockDelay)
        val farmer = mockFarmers.find { it.id == farmerId }
        return if (farmer != null) {
            val updated = farmer.copy(
                verificationStatus = "APPROVED",
                verifiedBy = "agri1",
                verifiedAt = "2025-01-${((kotlin.js.Date.now().toLong() % (28 * 24 * 60 * 60 * 1000)) / (24 * 60 * 60 * 1000) + 1)}T10:00:00Z",
                rejectionReason = null
            )
            val index = mockFarmers.indexOf(farmer)
            mockFarmers[index] = updated
            ApiResponse(success = true, data = updated)
        } else {
            ApiResponse(success = false, error = "Farmer not found")
        }
    }
    
    override suspend fun rejectFarmer(farmerId: String, request: FarmerApprovalRequest): ApiResponse<Farmer> {
        delay(mockDelay)
        val farmer = mockFarmers.find { it.id == farmerId }
        return if (farmer != null) {
            val updated = farmer.copy(
                verificationStatus = "REJECTED",
                verifiedBy = "agri1",
                verifiedAt = "2025-01-${((kotlin.js.Date.now().toLong() % (28 * 24 * 60 * 60 * 1000)) / (24 * 60 * 60 * 1000) + 1)}T10:00:00Z",
                rejectionReason = request.rejectionReason ?: "Document verification failed"
            )
            val index = mockFarmers.indexOf(farmer)
            mockFarmers[index] = updated
            ApiResponse(success = true, data = updated)
        } else {
            ApiResponse(success = false, error = "Farmer not found")
        }
    }
    
    override suspend fun getPendingDocuments(): ApiResponse<List<FarmerDocument>> {
        delay(mockDelay)
        val documents = listOf(
            FarmerDocument(
                id = "doc1",
                farmerId = "farmer1",
                documentType = "AADHAAR",
                documentName = "Aadhaar Card - Ravi Kumar",
                filePath = "/documents/farmer1/aadhaar.pdf",
                fileSizeBytes = 245760,
                mimeType = "application/pdf",
                verificationStatus = "PENDING",
                verifiedBy = null,
                verifiedAt = null,
                rejectionReason = null
            ),
            FarmerDocument(
                id = "doc2",
                farmerId = "farmer1",
                documentType = "LAND_REGISTRATION",
                documentName = "Land Registration - Plot A-12",
                filePath = "/documents/farmer1/land_reg.pdf",
                fileSizeBytes = 512000,
                mimeType = "application/pdf",
                verificationStatus = "PENDING",
                verifiedBy = null,
                verifiedAt = null,
                rejectionReason = null
            )
        )
        return ApiResponse(success = true, data = documents)
    }
    
    override suspend fun verifyDocument(documentId: String, request: DocumentVerificationRequest): ApiResponse<FarmerDocument> {
        delay(mockDelay)
        val document = FarmerDocument(
            id = documentId,
            farmerId = "farmer1",
            documentType = "AADHAAR",
            documentName = "Verified Document",
            filePath = "/documents/farmer1/aadhaar.pdf",
            verificationStatus = request.verificationStatus,
            verifiedBy = "agri1",
            verifiedAt = "2025-01-${((kotlin.js.Date.now().toLong() % (28 * 24 * 60 * 60 * 1000)) / (24 * 60 * 60 * 1000) + 1)}T10:00:00Z",
            rejectionReason = request.rejectionReason
        )
        return ApiResponse(success = true, data = document)
    }
    
    override suspend fun getFacilities(
        page: Int,
        limit: Int,
        district: String?,
        taluk: String?,
        type: String?
    ): ApiResponse<FacilityListResponse> {
        delay(mockDelay)
        var filtered = mockFacilities
        if (district != null) {
            filtered = filtered.filter { it.district == district }.toMutableList()
        }
        if (taluk != null) {
            filtered = filtered.filter { it.taluk == taluk }.toMutableList()
        }
        if (type != null) {
            filtered = filtered.filter { it.type == type }.toMutableList()
        }
        
        val start = (page - 1) * limit
        val end = minOf(start + limit, filtered.size)
        val paginated = filtered.slice(start until end)
        
        return ApiResponse(
            success = true,
            data = FacilityListResponse(
                facilities = paginated,
                total = filtered.size
            )
        )
    }
    
    override suspend fun getFacilityById(id: String): ApiResponse<Facility> {
        delay(mockDelay)
        val facility = mockFacilities.find { it.id == id }
        return if (facility != null) {
            ApiResponse(success = true, data = facility)
        } else {
            ApiResponse(success = false, error = "Facility not found")
        }
    }
    
    override suspend fun createFacility(facility: Facility): ApiResponse<Facility> {
        delay(mockDelay)
        val newFacility = facility.copy(id = "f${mockFacilities.size + 1}")
        mockFacilities.add(newFacility)
        return ApiResponse(success = true, data = newFacility)
    }
    
    override suspend fun updateFacility(id: String, facility: Facility): ApiResponse<Facility> {
        delay(mockDelay)
        val index = mockFacilities.indexOfFirst { it.id == id }
        return if (index >= 0) {
            val updated = facility.copy(id = id)
            mockFacilities[index] = updated
            ApiResponse(success = true, data = updated)
        } else {
            ApiResponse(success = false, error = "Facility not found")
        }
    }
    
    override suspend fun getFacilityHistory(facilityId: String): ApiResponse<List<FacilityHistory>> {
        delay(mockDelay)
        val history = listOf(
            FacilityHistory(
                id = "fh1",
                facilityId = facilityId,
                action = "CREATED",
                newValues = mapOf("name" to "Test Facility"),
                changedAt = "2025-01-01T10:00:00Z",
                changedBy = "admin1"
            ),
            FacilityHistory(
                id = "fh2",
                facilityId = facilityId,
                action = "UPDATED",
                oldValues = mapOf("availableCapacitySacks" to 8000),
                newValues = mapOf("availableCapacitySacks" to 7500),
                changedAt = "2025-01-15T14:30:00Z",
                changedBy = "admin1"
            )
        )
        return ApiResponse(success = true, data = history)
    }
    
    override suspend fun checkBookingAvailability(request: BookingCheckRequest): ApiResponse<BookingCheckResponse> {
        delay(mockDelay)
        val facility = mockFacilities.find { it.id == request.facilityId }
        return if (facility != null) {
            val available = facility.availableCapacitySacks >= request.quantitySacks
            ApiResponse(
                success = true,
                data = BookingCheckResponse(
                    available = available,
                    availCount = facility.availableCapacitySacks
                )
            )
        } else {
            ApiResponse(success = false, error = "Facility not found")
        }
    }
    
    override suspend fun getBookings(
        page: Int,
        limit: Int,
        farmerId: String?,
        facilityId: String?,
        status: String?
    ): ApiResponse<BookingListResponse> {
        delay(mockDelay)
        var filtered = mockBookings
        if (farmerId != null) {
            filtered = filtered.filter { it.farmerId == farmerId }.toMutableList()
        }
        if (facilityId != null) {
            filtered = filtered.filter { it.facilityId == facilityId }.toMutableList()
        }
        if (status != null) {
            filtered = filtered.filter { it.status == status }.toMutableList()
        }
        
        val start = (page - 1) * limit
        val end = minOf(start + limit, filtered.size)
        val paginated = filtered.slice(start until end)
        
        return ApiResponse(
            success = true,
            data = BookingListResponse(
                bookings = paginated,
                total = filtered.size
            )
        )
    }
    
    override suspend fun getBookingById(id: String): ApiResponse<Booking> {
        delay(mockDelay)
        val booking = mockBookings.find { it.id == id }
        return if (booking != null) {
            ApiResponse(success = true, data = booking)
        } else {
            ApiResponse(success = false, error = "Booking not found")
        }
    }
    
    override suspend fun createBooking(request: CreateBookingRequest): ApiResponse<Booking> {
        delay(mockDelay)
        val facility = mockFacilities.find { it.id == request.facilityId }
        return if (facility != null && facility.availableCapacitySacks >= request.quantitySacks) {
            val newBooking = Booking(
                id = "b${mockBookings.size + 1}",
                farmerId = "farmer2", // Mock farmer ID
                farmerName = "Mohan Reddy",
                facilityId = request.facilityId,
                facilityName = facility.name,
                cropType = request.cropType,
                quantitySacks = request.quantitySacks,
                status = "PENDING",
                pricePerSack = facility.pricePerSack,
                priceTotal = (facility.pricePerSack ?: 0.0) * request.quantitySacks,
                startDate = request.startDate,
                endDate = request.endDate,
                notes = request.notes,
                createdAt = "2025-01-${((kotlin.js.Date.now().toLong() % (28 * 24 * 60 * 60 * 1000)) / (24 * 60 * 60 * 1000) + 1)}T10:00:00Z"
            )
            mockBookings.add(newBooking)
            // Update facility availability
            val facilityIndex = mockFacilities.indexOf(facility)
            mockFacilities[facilityIndex] = facility.copy(
                availableCapacitySacks = facility.availableCapacitySacks - request.quantitySacks
            )
            ApiResponse(success = true, data = newBooking)
        } else {
            ApiResponse(success = false, error = "Facility not found or insufficient capacity")
        }
    }
    
    override suspend fun cancelBooking(id: String): ApiResponse<Booking> {
        delay(mockDelay)
        val booking = mockBookings.find { it.id == id }
        return if (booking != null && booking.status != "CANCELLED") {
            val cancelled = booking.copy(status = "CANCELLED")
            val index = mockBookings.indexOf(booking)
            mockBookings[index] = cancelled
            
            // Restore facility capacity
            val facility = mockFacilities.find { it.id == booking.facilityId }
            if (facility != null) {
                val facilityIndex = mockFacilities.indexOf(facility)
                mockFacilities[facilityIndex] = facility.copy(
                    availableCapacitySacks = facility.availableCapacitySacks + booking.quantitySacks
                )
            }
            
            ApiResponse(success = true, data = cancelled)
        } else {
            ApiResponse(success = false, error = "Booking not found or already cancelled")
        }
    }
    
    override suspend fun getBookingHistory(bookingId: String): ApiResponse<List<BookingHistory>> {
        delay(mockDelay)
        val history = listOf(
            BookingHistory(
                id = "bh1",
                bookingId = bookingId,
                action = "CREATED",
                newStatus = "PENDING",
                changedAt = "2025-01-20T09:00:00Z",
                changedBy = "farmer2"
            ),
            BookingHistory(
                id = "bh2",
                bookingId = bookingId,
                action = "STATUS_CHANGED",
                oldStatus = "PENDING",
                newStatus = "CONFIRMED",
                changedAt = "2025-01-21T10:00:00Z",
                changedBy = "admin1"
            )
        )
        return ApiResponse(success = true, data = history)
    }
    
    override suspend fun getStorageRecords(
        page: Int,
        limit: Int,
        farmerId: String?
    ): ApiResponse<StorageRecordListResponse> {
        delay(mockDelay)
        var filtered = mockStorageRecords
        if (farmerId != null) {
            filtered = filtered.filter { it.farmerId == farmerId }.toMutableList()
        }
        
        val start = (page - 1) * limit
        val end = minOf(start + limit, filtered.size)
        val paginated = filtered.slice(start until end)
        
        return ApiResponse(
            success = true,
            data = StorageRecordListResponse(
                records = paginated,
                total = filtered.size
            )
        )
    }
    
    override suspend fun getStorageRecordById(id: String): ApiResponse<StorageRecord> {
        delay(mockDelay)
        val record = mockStorageRecords.find { it.id == id }
        return if (record != null) {
            ApiResponse(success = true, data = record)
        } else {
            ApiResponse(success = false, error = "Storage record not found")
        }
    }
    
    override suspend fun getDistricts(): ApiResponse<List<District>> {
        delay(mockDelay)
        val districts = listOf(
            District(id = "d1", name = "Coimbatore", state = "Tamil Nadu", code = "CB"),
            District(id = "d2", name = "Tirupur", state = "Tamil Nadu", code = "TP"),
            District(id = "d3", name = "Erode", state = "Tamil Nadu", code = "ER")
        )
        return ApiResponse(success = true, data = districts)
    }
    
    override suspend fun getTaluks(districtId: String): ApiResponse<List<Taluk>> {
        delay(mockDelay)
        val taluks = listOf(
            Taluk(id = "t1", districtId = districtId, name = "Pollachi", code = "POL"),
            Taluk(id = "t2", districtId = districtId, name = "Valparai", code = "VAL"),
            Taluk(id = "t3", districtId = districtId, name = "Udumalpet", code = "UDU")
        )
        return ApiResponse(success = true, data = taluks)
    }
    
    override suspend fun getVillages(talukId: String): ApiResponse<List<Village>> {
        delay(mockDelay)
        val villages = listOf(
            Village(id = "v1", talukId = talukId, name = "Kinathukadavu", code = "KIN"),
            Village(id = "v2", talukId = talukId, name = "Udumalpet", code = "UDU"),
            Village(id = "v3", talukId = talukId, name = "Pollachi", code = "POL")
        )
        return ApiResponse(success = true, data = villages)
    }
    
    override suspend fun getAgriDeptUsers(): ApiResponse<List<User>> {
        delay(mockDelay)
        val users = listOf(
            User(id = "agri1", username = "agri", role = "AGRI_DEPT", email = "agri@example.com", phone = "+91-9876543210", isActive = true),
            User(id = "agri2", username = "agri2", role = "AGRI_DEPT", email = "agri2@example.com", phone = "+91-9876543211", isActive = true)
        )
        return ApiResponse(success = true, data = users)
    }
    
    override suspend fun createAgriDeptUser(request: CreateAgriDeptUserRequest): ApiResponse<User> {
        delay(mockDelay)
        val newUser = User(
            id = "agri${kotlin.js.Date.now().toLong()}",
            username = request.username,
            role = "AGRI_DEPT",
            email = request.email,
            phone = request.phone,
            isActive = true
        )
        return ApiResponse(success = true, data = newUser)
    }
    
    override suspend fun updateAgriDeptUser(id: String, request: UpdateAgriDeptUserRequest): ApiResponse<User> {
        delay(mockDelay)
        val existingUser = User(id = id, username = "agri", role = "AGRI_DEPT", email = request.email, phone = request.phone, isActive = request.isActive ?: true)
        return ApiResponse(success = true, data = existingUser)
    }
    
    override suspend fun deleteAgriDeptUser(id: String): ApiResponse<Unit> {
        delay(mockDelay)
        return ApiResponse(success = true, data = Unit)
    }
}

