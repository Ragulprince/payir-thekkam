package pages.admin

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

fun renderLoginPage(router: Router): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "login-container"
    
    container.innerHTML = """
        <div class="login-card">
            <div class="login-card-content">
                <div class="login-icon">
                    <svg width="80" height="80" viewBox="0 0 80 80" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <circle cx="40" cy="40" r="38" fill="url(#gradient1)" opacity="0.2"/>
                        <path d="M40 20L50 30H45V45H35V30H30L40 20Z" fill="url(#gradient1)"/>
                        <path d="M25 50H55V60H25V50Z" fill="url(#gradient1)"/>
                        <path d="M25 50V45C25 40 30 35 40 35C50 35 55 40 55 45V50" stroke="url(#gradient1)" stroke-width="2" stroke-linecap="round"/>
                        <defs>
                            <linearGradient id="gradient1" x1="0%" y1="0%" x2="100%" y2="100%">
                                <stop offset="0%" style="stop-color:#10b981;stop-opacity:1" />
                                <stop offset="100%" style="stop-color:#059669;stop-opacity:1" />
                            </linearGradient>
                        </defs>
                    </svg>
                </div>
                <h1>PAYIR THEKKAM</h1>
                <h2>Admin Portal</h2>
                <form id="login-form">
                    <div class="form-group">
                        <label for="username">
                            <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                <path d="M10 10C12.7614 10 15 7.76142 15 5C15 2.23858 12.7614 0 10 0C7.23858 0 5 2.23858 5 5C5 7.76142 7.23858 10 10 10Z" fill="#10b981"/>
                                <path d="M10 12C5.58172 12 2 13.7909 2 16V20H18V16C18 13.7909 14.4183 12 10 12Z" fill="#10b981"/>
                            </svg>
                            Username
                        </label>
                        <input type="text" id="username" name="username" placeholder="Enter your username" required />
                    </div>
                    <div class="form-group">
                        <label for="password">
                            <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                <rect x="7" y="8" width="6" height="8" rx="1" fill="#10b981"/>
                                <path d="M6 8V6C6 3.79086 7.79086 2 10 2C12.2091 2 14 3.79086 14 6V8" stroke="#10b981" stroke-width="2" stroke-linecap="round"/>
                                <circle cx="10" cy="13" r="1" fill="white"/>
                            </svg>
                            Password
                        </label>
                        <input type="password" id="password" name="password" placeholder="Enter your password" required />
                    </div>
                    <div id="login-error" class="error-message" style="display: none;"></div>
                    <button type="submit" class="btn btn-primary btn-login">
                        <span>Login</span>
                        <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                            <path d="M7 4L13 10L7 16" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                    </button>
                </form>
                <div class="login-hint">
                    <p><strong>Mock Credentials:</strong></p>
                    <p>Admin: username: <code>admin</code>, password: <code>admin123</code></p>
                    <p>Agri Dept: username: <code>agri</code>, password: <code>agri123</code></p>
                </div>
            </div>
        </div>
    """.trimIndent()
    
    val form = container.querySelector("#login-form")?.asHTMLFormElement()
    val errorDiv = container.querySelector("#login-error") as HTMLElement
    
    form?.addEventListener("submit", { event: Event ->
        event.preventDefault()
        val usernameInput = container.querySelector("#username")?.asHTMLInputElement()
        val passwordInput = container.querySelector("#password")?.asHTMLInputElement()
        
        val username = usernameInput?.value ?: ""
        val password = passwordInput?.value ?: ""
        
        val scope = MainScope()
        scope.launch {
            val apiService = ApiServiceFactory.create()
            val response = apiService.login(username, password)
            
            if (response.success && response.data != null) {
                AuthService.setUser(response.data!!)
                errorDiv.style.display = "none"
                
                // Redirect based on role
                when (response.data!!.role) {
                    "ADMIN" -> router.navigate("/dashboard")
                    "AGRI_DEPT" -> router.navigate("/farmers/pending")
                    else -> router.navigate("/dashboard")
                }
            } else {
                errorDiv.textContent = response.error ?: "Login failed"
                errorDiv.style.display = "block"
            }
        }
    })
    
    return container
}

