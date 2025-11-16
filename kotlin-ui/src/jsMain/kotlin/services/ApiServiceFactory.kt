package services

import config.ApiConfig

/**
 * Factory to create API service instance based on configuration
 * Switch between MockApiService and RealApiService easily
 */
object ApiServiceFactory {
    fun create(): ApiServiceInterface {
        return if (ApiConfig.USE_MOCK_API) {
            MockApiService()
        } else {
            RealApiService()
        }
    }
}

