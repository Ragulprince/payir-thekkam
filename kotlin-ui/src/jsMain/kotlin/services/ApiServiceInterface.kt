package services

import models.*
import kotlinx.coroutines.delay

/**
 * Interface for API service - can be implemented by MockApiService or RealApiService
 */
interface ApiServiceInterface {
    // Auth
    suspend fun login(username: String, password: String): ApiResponse<LoginResponse>
    suspend fun logout(): ApiResponse<Unit>
    
    // Farmers
    suspend fun getFarmers(page: Int = 1, limit: Int = 20, status: String? = null): ApiResponse<FarmerListResponse>
    suspend fun getFarmerById(id: String): ApiResponse<Farmer>
    suspend fun getFarmerCropPlantings(farmerId: String): ApiResponse<List<CropPlanting>>
    
    // Agri Dept - Farmer Approval
    suspend fun getPendingFarmers(): ApiResponse<List<Farmer>>
    suspend fun approveFarmer(farmerId: String, request: FarmerApprovalRequest): ApiResponse<Farmer>
    suspend fun rejectFarmer(farmerId: String, request: FarmerApprovalRequest): ApiResponse<Farmer>
    
    // Documents
    suspend fun getPendingDocuments(): ApiResponse<List<FarmerDocument>>
    suspend fun verifyDocument(documentId: String, request: DocumentVerificationRequest): ApiResponse<FarmerDocument>
    
    // Facilities
    suspend fun getFacilities(
        page: Int = 1,
        limit: Int = 20,
        district: String? = null,
        taluk: String? = null,
        type: String? = null
    ): ApiResponse<FacilityListResponse>
    suspend fun getFacilityById(id: String): ApiResponse<Facility>
    suspend fun createFacility(facility: Facility): ApiResponse<Facility>
    suspend fun updateFacility(id: String, facility: Facility): ApiResponse<Facility>
    suspend fun getFacilityHistory(facilityId: String): ApiResponse<List<FacilityHistory>>
    
    // Bookings
    suspend fun checkBookingAvailability(request: BookingCheckRequest): ApiResponse<BookingCheckResponse>
    suspend fun getBookings(
        page: Int = 1,
        limit: Int = 20,
        farmerId: String? = null,
        facilityId: String? = null,
        status: String? = null
    ): ApiResponse<BookingListResponse>
    suspend fun getBookingById(id: String): ApiResponse<Booking>
    suspend fun createBooking(request: CreateBookingRequest): ApiResponse<Booking>
    suspend fun cancelBooking(id: String): ApiResponse<Booking>
    suspend fun getBookingHistory(bookingId: String): ApiResponse<List<BookingHistory>>
    
    // Storage Records
    suspend fun getStorageRecords(
        page: Int = 1,
        limit: Int = 20,
        farmerId: String? = null
    ): ApiResponse<StorageRecordListResponse>
    suspend fun getStorageRecordById(id: String): ApiResponse<StorageRecord>
    
    // Locations
    suspend fun getDistricts(): ApiResponse<List<District>>
    suspend fun getTaluks(districtId: String): ApiResponse<List<Taluk>>
    suspend fun getVillages(talukId: String): ApiResponse<List<Village>>
    
    // Admin - Agri Dept User Management
    suspend fun getAgriDeptUsers(): ApiResponse<List<User>>
    suspend fun createAgriDeptUser(request: CreateAgriDeptUserRequest): ApiResponse<User>
    suspend fun updateAgriDeptUser(id: String, request: UpdateAgriDeptUserRequest): ApiResponse<User>
    suspend fun deleteAgriDeptUser(id: String): ApiResponse<Unit>
}

