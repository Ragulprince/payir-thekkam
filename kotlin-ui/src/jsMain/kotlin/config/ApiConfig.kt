package config

object ApiConfig {
    // Set to true to use mock API, false to use real API
    const val USE_MOCK_API = false
    
    // Real API base URL (used when USE_MOCK_API is false)
    const val API_BASE_URL = "http://127.0.0.1:3000/api/v1"
}

