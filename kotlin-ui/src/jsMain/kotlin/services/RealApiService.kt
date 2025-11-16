package services

import models.*
import kotlinx.coroutines.await
import kotlinx.browser.window
import org.w3c.fetch.RequestInit
import config.ApiConfig
import kotlin.js.Json
import kotlin.js.JSON
import utils.jsonOf
import services.AuthService

/**
 * Real API Service - calls actual backend API
 * This will be used when USE_MOCK_API is set to false
 */
class RealApiService : ApiServiceInterface {
    
    private val baseUrl = ApiConfig.API_BASE_URL
    
    private suspend fun request(
        method: String,
        path: String,
        body: dynamic = null,
        requiresAuth: Boolean = true
    ): dynamic {
        val headers: dynamic = js("{}")
        headers["Content-Type"] = "application/json"
        
        if (requiresAuth) {
            val token = AuthService.getToken()
            if (token != null) {
                headers["Authorization"] = "Bearer $token"
            }
        }
        
        val init = RequestInit(
            method = method,
            headers = headers,
            body = if (body != null) JSON.stringify(body) else undefined
        )
        
        val response = window.fetch("$baseUrl$path", init).await()
        
        val jsonResponse = response.json().await().unsafeCast<dynamic>()
        
        if (!response.ok) {
            val errorMessage = jsonResponse.error as? String ?: jsonResponse.message as? String ?: "API Error: ${response.status}"
            throw Exception(errorMessage)
        }
        
        return jsonResponse
    }
    
    private suspend fun get(path: String, requiresAuth: Boolean = true): dynamic {
        return request("GET", path, null, requiresAuth)
    }
    
    private suspend fun post(path: String, body: dynamic = null, requiresAuth: Boolean = true): dynamic {
        return request("POST", path, body, requiresAuth)
    }
    
    private suspend fun put(path: String, body: dynamic = null, requiresAuth: Boolean = true): dynamic {
        return request("PUT", path, body, requiresAuth)
    }
    
    private suspend fun delete(path: String, requiresAuth: Boolean = true): dynamic {
        return request("DELETE", path, null, requiresAuth)
    }
    
    override suspend fun login(username: String, password: String): ApiResponse<LoginResponse> {
        return try {
            val body = jsonOf("username" to username, "password" to password)
            val response = post("/auth/login", body, false)
            val data = response.unsafeCast<dynamic>()
            val loginData = LoginResponse(
                userId = data.userId as? String ?: (data.user?.id as? String ?: ""),
                username = data.username as? String ?: (data.user?.username as? String ?: ""),
                role = data.role as? String ?: (data.user?.role as? String ?: ""),
                token = data.token as? String ?: ""
            )
            ApiResponse(success = true, data = loginData)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Login failed")
        }
    }
    
    override suspend fun logout(): ApiResponse<Unit> {
        return try {
            post("/auth/logout")
            AuthService.logout()
            ApiResponse(success = true, data = Unit)
        } catch (e: Exception) {
            AuthService.logout() // Still logout locally even if API call fails
            ApiResponse(success = false, error = e.message ?: "Logout failed")
        }
    }
    
    override suspend fun getFarmers(page: Int, limit: Int, status: String?): ApiResponse<FarmerListResponse> {
        return try {
            var path = "/farmers?page=$page&limit=$limit"
            if (status != null) path += "&status=$status"
            val response = get(path)
            ApiResponse(success = true, data = response as FarmerListResponse)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch farmers")
        }
    }
    
    override suspend fun getFarmerById(id: String): ApiResponse<Farmer> {
        return try {
            val response = get("/farmers/$id")
            ApiResponse(success = true, data = response as Farmer)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch farmer")
        }
    }
    
    override suspend fun getFarmerCropPlantings(farmerId: String): ApiResponse<List<CropPlanting>> {
        return try {
            val response = get("/farmers/$farmerId/crop-plantings")
            ApiResponse(success = true, data = response as List<CropPlanting>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch crop plantings")
        }
    }
    
    override suspend fun getPendingFarmers(): ApiResponse<List<Farmer>> {
        return try {
            val response = get("/agri/farmers/pending")
            ApiResponse(success = true, data = response as List<Farmer>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch pending farmers")
        }
    }
    
    override suspend fun approveFarmer(farmerId: String, request: FarmerApprovalRequest): ApiResponse<Farmer> {
        return try {
            val response = post("/agri/farmers/$farmerId/approve", request)
            ApiResponse(success = true, data = response as Farmer)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to approve farmer")
        }
    }
    
    override suspend fun rejectFarmer(farmerId: String, request: FarmerApprovalRequest): ApiResponse<Farmer> {
        return try {
            val response = post("/agri/farmers/$farmerId/reject", request)
            ApiResponse(success = true, data = response as Farmer)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to reject farmer")
        }
    }
    
    override suspend fun getPendingDocuments(): ApiResponse<List<FarmerDocument>> {
        return try {
            val response = get("/agri/documents/pending")
            ApiResponse(success = true, data = response as List<FarmerDocument>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch pending documents")
        }
    }
    
    override suspend fun verifyDocument(documentId: String, request: DocumentVerificationRequest): ApiResponse<FarmerDocument> {
        return try {
            val response = post("/agri/documents/$documentId/verify", request)
            ApiResponse(success = true, data = response as FarmerDocument)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to verify document")
        }
    }
    
    override suspend fun getFacilities(
        page: Int,
        limit: Int,
        district: String?,
        taluk: String?,
        type: String?
    ): ApiResponse<FacilityListResponse> {
        return try {
            var path = "/facilities?page=$page&limit=$limit"
            if (district != null) path += "&district=$district"
            if (taluk != null) path += "&taluk=$taluk"
            if (type != null) path += "&type=$type"
            val response = get(path)
            ApiResponse(success = true, data = response as FacilityListResponse)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch facilities")
        }
    }
    
    override suspend fun getFacilityById(id: String): ApiResponse<Facility> {
        return try {
            val response = get("/facilities/$id")
            ApiResponse(success = true, data = response as Facility)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch facility")
        }
    }
    
    override suspend fun createFacility(facility: Facility): ApiResponse<Facility> {
        return try {
            val response = post("/facilities", facility)
            ApiResponse(success = true, data = response as Facility)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to create facility")
        }
    }
    
    override suspend fun updateFacility(id: String, facility: Facility): ApiResponse<Facility> {
        return try {
            val response = put("/facilities/$id", facility)
            ApiResponse(success = true, data = response as Facility)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to update facility")
        }
    }
    
    override suspend fun getFacilityHistory(facilityId: String): ApiResponse<List<FacilityHistory>> {
        return try {
            val response = get("/facilities/$facilityId/history")
            ApiResponse(success = true, data = response as List<FacilityHistory>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch facility history")
        }
    }
    
    override suspend fun checkBookingAvailability(request: BookingCheckRequest): ApiResponse<BookingCheckResponse> {
        return try {
            val response = post("/bookings/check", request)
            ApiResponse(success = true, data = response as BookingCheckResponse)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to check availability")
        }
    }
    
    override suspend fun getBookings(
        page: Int,
        limit: Int,
        farmerId: String?,
        facilityId: String?,
        status: String?
    ): ApiResponse<BookingListResponse> {
        return try {
            var path = "/bookings?page=$page&limit=$limit"
            if (farmerId != null) path += "&farmerId=$farmerId"
            if (facilityId != null) path += "&facilityId=$facilityId"
            if (status != null) path += "&status=$status"
            val response = get(path)
            ApiResponse(success = true, data = response as BookingListResponse)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch bookings")
        }
    }
    
    override suspend fun getBookingById(id: String): ApiResponse<Booking> {
        return try {
            val response = get("/bookings/$id")
            ApiResponse(success = true, data = response as Booking)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch booking")
        }
    }
    
    override suspend fun createBooking(request: CreateBookingRequest): ApiResponse<Booking> {
        return try {
            val response = post("/bookings", request)
            ApiResponse(success = true, data = response as Booking)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to create booking")
        }
    }
    
    override suspend fun cancelBooking(id: String): ApiResponse<Booking> {
        return try {
            val response = post("/bookings/$id/cancel")
            ApiResponse(success = true, data = response as Booking)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to cancel booking")
        }
    }
    
    override suspend fun getBookingHistory(bookingId: String): ApiResponse<List<BookingHistory>> {
        return try {
            val response = get("/bookings/$bookingId/history")
            ApiResponse(success = true, data = response as List<BookingHistory>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch booking history")
        }
    }
    
    override suspend fun getStorageRecords(
        page: Int,
        limit: Int,
        farmerId: String?
    ): ApiResponse<StorageRecordListResponse> {
        return try {
            var path = "/storage-records?page=$page&limit=$limit"
            if (farmerId != null) path += "&farmerId=$farmerId"
            val response = get(path)
            ApiResponse(success = true, data = response as StorageRecordListResponse)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch storage records")
        }
    }
    
    override suspend fun getStorageRecordById(id: String): ApiResponse<StorageRecord> {
        return try {
            val response = get("/storage-records/$id")
            ApiResponse(success = true, data = response as StorageRecord)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch storage record")
        }
    }
    
    override suspend fun getDistricts(): ApiResponse<List<District>> {
        return try {
            val response = get("/locations/districts", false)
            ApiResponse(success = true, data = response as List<District>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch districts")
        }
    }
    
    override suspend fun getTaluks(districtId: String): ApiResponse<List<Taluk>> {
        return try {
            val response = get("/locations/$districtId/taluks", false)
            ApiResponse(success = true, data = response as List<Taluk>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch taluks")
        }
    }
    
    override suspend fun getVillages(talukId: String): ApiResponse<List<Village>> {
        return try {
            val response = get("/locations/$talukId/villages", false)
            ApiResponse(success = true, data = response as List<Village>)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch villages")
        }
    }
    
    override suspend fun getAgriDeptUsers(): ApiResponse<List<User>> {
        return try {
            val response = get("/admin/agri-dept-users")
            val responseData = response.unsafeCast<dynamic>()
            // Handle both array response and wrapped response
            val usersList = when {
                responseData.data != null -> (responseData.data as Array<dynamic>)
                responseData is Array<*> -> (responseData as Array<dynamic>)
                else -> arrayOf(responseData)
            }
            val users = usersList.map {
                User(
                    id = it.id as String,
                    username = it.username as String,
                    role = it.role as String,
                    email = it.email as? String,
                    phone = it.phone as? String,
                    isActive = (it.isActive as? Boolean) ?: true
                )
            }
            ApiResponse(success = true, data = users)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to fetch agri dept users")
        }
    }
    
    override suspend fun createAgriDeptUser(request: CreateAgriDeptUserRequest): ApiResponse<User> {
        return try {
            val body = js("{}").apply {
                asDynamic().username = request.username
                asDynamic().password = request.password
                request.email?.let { asDynamic().email = it }
                request.phone?.let { asDynamic().phone = it }
            }
            val response = post("/admin/agri-dept-users", body)
            val responseData = response.unsafeCast<dynamic>()
            val dataObj = if (responseData.data != null) responseData.data else responseData
            val data = dataObj.unsafeCast<dynamic>()
            val user = User(
                id = data.id as String,
                username = data.username as String,
                role = data.role as String,
                email = data.email as? String,
                phone = data.phone as? String,
                isActive = (data.isActive as? Boolean) ?: true
            )
            ApiResponse(success = true, data = user)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to create agri dept user")
        }
    }
    
    override suspend fun updateAgriDeptUser(id: String, request: UpdateAgriDeptUserRequest): ApiResponse<User> {
        return try {
            val body = js("{}").apply {
                request.email?.let { asDynamic().email = it }
                request.phone?.let { asDynamic().phone = it }
                request.isActive?.let { asDynamic().isActive = it }
            }
            val response = put("/admin/agri-dept-users/$id", body)
            val responseData = response.unsafeCast<dynamic>()
            val dataObj = if (responseData.data != null) responseData.data else responseData
            val data = dataObj.unsafeCast<dynamic>()
            val user = User(
                id = data.id as String,
                username = data.username as String,
                role = data.role as String,
                email = data.email as? String,
                phone = data.phone as? String,
                isActive = (data.isActive as? Boolean) ?: true
            )
            ApiResponse(success = true, data = user)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to update agri dept user")
        }
    }
    
    override suspend fun deleteAgriDeptUser(id: String): ApiResponse<Unit> {
        return try {
            delete("/admin/agri-dept-users/$id")
            ApiResponse(success = true, data = Unit)
        } catch (e: Exception) {
            ApiResponse(success = false, error = e.message ?: "Failed to delete agri dept user")
        }
    }
}


