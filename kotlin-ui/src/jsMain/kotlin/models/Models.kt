package models

// Common User model
data class User(
    val id: String,
    val username: String,
    val role: String, // FARMER, ADMIN, AGRI_DEPT
    val email: String? = null,
    val phone: String? = null,
    val isActive: Boolean = true
)

// Auth models
data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val userId: String,
    val username: String,
    val role: String,
    val token: String
)

// Farmer models
data class Farmer(
    val id: String,
    val userId: String,
    val name: String,
    val aadhaarNumber: String? = null,
    val district: String,
    val taluk: String,
    val village: String,
    val address: String? = null,
    val verificationStatus: String, // PENDING, APPROVED, REJECTED
    val verifiedBy: String? = null,
    val verifiedAt: String? = null,
    val rejectionReason: String? = null
)

data class FarmerListResponse(
    val farmers: List<Farmer>,
    val total: Int
)

// Crop Planting models
data class CropPlanting(
    val id: String,
    val farmerId: String,
    val cropType: String,
    val season: String, // KHARIF, RABI, ZAID
    val year: Int,
    val areaMeasurement: Double,
    val measurementUnit: String, // ACRES, HECTARES
    val district: String,
    val taluk: String,
    val village: String,
    val plotDetails: String? = null,
    val plantingDate: String? = null,
    val expectedHarvestDate: String? = null,
    val status: String // PLANTED, GROWING, HARVESTED, CANCELLED
)

// Facility models
data class Facility(
    val id: String,
    val name: String,
    val type: String, // GOVERNMENT, PRIVATE_MILL, COMMUNITY
    val district: String,
    val taluk: String,
    val village: String,
    val address: String? = null,
    val totalCapacitySacks: Int,
    val availableCapacitySacks: Int,
    val pricePerSack: Double? = null,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val ownerType: String? = null,
    val isActive: Boolean = true
)

data class FacilityListResponse(
    val facilities: List<Facility>,
    val total: Int
)

// Booking models
data class Booking(
    val id: String,
    val farmerId: String,
    val farmerName: String? = null,
    val facilityId: String,
    val facilityName: String? = null,
    val cropType: String,
    val quantitySacks: Int,
    val status: String, // PENDING, CONFIRMED, CANCELLED, COMPLETED
    val pricePerSack: Double? = null,
    val priceTotal: Double? = null,
    val startDate: String,
    val endDate: String? = null,
    val notes: String? = null,
    val createdAt: String? = null
)

data class BookingListResponse(
    val bookings: List<Booking>,
    val total: Int
)

data class CreateBookingRequest(
    val facilityId: String,
    val cropType: String,
    val quantitySacks: Int,
    val startDate: String,
    val endDate: String? = null,
    val notes: String? = null
)

data class BookingCheckRequest(
    val facilityId: String,
    val quantitySacks: Int
)

data class BookingCheckResponse(
    val available: Boolean,
    val availCount: Int
)

// Storage Record models
data class StorageRecord(
    val id: String,
    val farmerId: String,
    val farmerName: String? = null,
    val bookingId: String? = null,
    val cropType: String,
    val quantitySacks: Int,
    val storageType: String? = null,
    val moisturePercent: Double? = null,
    val storageLocationDesc: String? = null,
    val facilityId: String? = null,
    val facilityName: String? = null,
    val storedDate: String? = null
)

data class StorageRecordListResponse(
    val records: List<StorageRecord>,
    val total: Int
)

// Document models
data class FarmerDocument(
    val id: String,
    val farmerId: String,
    val documentType: String,
    val documentName: String,
    val filePath: String,
    val fileSizeBytes: Long? = null,
    val mimeType: String? = null,
    val verificationStatus: String, // PENDING, VERIFIED, REJECTED
    val verifiedBy: String? = null,
    val verifiedAt: String? = null,
    val rejectionReason: String? = null
)

// Location models
data class District(
    val id: String,
    val name: String,
    val state: String? = null,
    val code: String? = null
)

data class Taluk(
    val id: String,
    val districtId: String,
    val name: String,
    val code: String? = null
)

data class Village(
    val id: String,
    val talukId: String,
    val name: String,
    val code: String? = null
)

// Agri Dept models
data class FarmerApprovalRequest(
    val rejectionReason: String? = null
)

data class DocumentVerificationRequest(
    val verificationStatus: String, // VERIFIED, REJECTED
    val rejectionReason: String? = null
)

// Admin - Agri Dept User Management
data class CreateAgriDeptUserRequest(
    val username: String,
    val password: String,
    val email: String? = null,
    val phone: String? = null
)

data class UpdateAgriDeptUserRequest(
    val email: String? = null,
    val phone: String? = null,
    val isActive: Boolean? = null
)

// History/Audit models
data class FacilityHistory(
    val id: String,
    val facilityId: String,
    val action: String,
    val changedFields: Map<String, Any>? = null,
    val oldValues: Map<String, Any>? = null,
    val newValues: Map<String, Any>? = null,
    val changedAt: String,
    val changedBy: String
)

data class BookingHistory(
    val id: String,
    val bookingId: String,
    val action: String,
    val oldStatus: String? = null,
    val newStatus: String? = null,
    val changedFields: Map<String, Any>? = null,
    val changedAt: String,
    val changedBy: String
)

// API Response wrapper
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val error: String? = null
)

