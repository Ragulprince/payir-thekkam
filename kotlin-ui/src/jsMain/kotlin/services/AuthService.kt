package services

import models.LoginResponse
import kotlinx.browser.window

object AuthService {
    private const val AUTH_KEY = "auth_user"
    private const val TOKEN_KEY = "auth_token"
    
    private var currentUser: LoginResponse? = null
    
    init {
        // Load from localStorage on init
        loadFromStorage()
    }
    
    fun isAuthenticated(): Boolean {
        return currentUser != null
    }
    
    fun getCurrentUser(): LoginResponse? {
        return currentUser
    }
    
    fun getUserRole(): String? {
        return currentUser?.role
    }
    
    fun isAdmin(): Boolean {
        return currentUser?.role == "ADMIN"
    }
    
    fun isAgriDept(): Boolean {
        return currentUser?.role == "AGRI_DEPT"
    }
    
    fun setUser(loginResponse: LoginResponse) {
        currentUser = loginResponse
        saveToStorage(loginResponse)
    }
    
    fun logout() {
        currentUser = null
        window.localStorage.removeItem(AUTH_KEY)
        window.localStorage.removeItem(TOKEN_KEY)
    }
    
    private fun saveToStorage(loginResponse: LoginResponse) {
        // Simple JSON stringify for now
        val json = """{"userId":"${loginResponse.userId}","username":"${loginResponse.username}","role":"${loginResponse.role}","token":"${loginResponse.token}"}"""
        window.localStorage.setItem(AUTH_KEY, json)
        window.localStorage.setItem(TOKEN_KEY, loginResponse.token)
    }
    
    private fun loadFromStorage() {
        try {
            val stored = window.localStorage.getItem(AUTH_KEY)
            if (stored != null) {
                // Simple JSON parse
                val json = js("JSON.parse(stored)")
                currentUser = LoginResponse(
                    userId = json.userId as String,
                    username = json.username as String,
                    role = json.role as String,
                    token = json.token as String
                )
            }
        } catch (e: Exception) {
            println("Failed to load auth from storage: ${e.message}")
            currentUser = null
        }
    }
    
    fun getToken(): String? {
        return currentUser?.token ?: window.localStorage.getItem(TOKEN_KEY)
    }
}
