package pages.admin

import org.w3c.dom.*
import org.w3c.dom.events.Event
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import services.ApiServiceFactory
import services.AuthService
import utils.Router
import utils.alert
import utils.asHTMLInputElement
import utils.asHTMLFormElement
import models.*

fun renderAgriDeptUsersPage(router: Router): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "agri-dept-users-container"
    
    if (!AuthService.isAuthenticated() || !AuthService.isAdmin()) {
        router.navigate("/dashboard")
        return container
    }
    
    container.innerHTML = """
        <div class="page-header">
            <h1>Agri Dept Users Management</h1>
            <button id="add-user-btn" class="btn btn-primary">+ Add New User</button>
        </div>
        
        <div id="users-list" class="users-list">
            <p>Loading users...</p>
        </div>
    """.trimIndent()
    
    fun showEditUserForm(user: models.User) {
        alert("Edit functionality coming soon!")
    }
    
    fun loadUsers() {
        val scope = MainScope()
        scope.launch {
            val apiService = ApiServiceFactory.create()
            val response = apiService.getAgriDeptUsers()
            
            val listDiv = container.querySelector("#users-list") as HTMLElement
            
            if (response.success && response.data != null) {
                val users = response.data!!
                
                if (users.isEmpty()) {
                    listDiv.innerHTML = "<div style='text-align: center; padding: 3rem; color: var(--text-secondary);'><p style='font-size: 1.2rem;'>No agri dept users found.</p></div>"
                } else {
                    listDiv.innerHTML = """
                        <div class="data-table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Username</th>
                                        <th>Email</th>
                                        <th>Phone</th>
                                        <th>Status</th>
                                        <th>Created At</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    ${users.joinToString("") { user ->
                                        """
                                        <tr data-id="${user.id}">
                                            <td><strong>${user.username}</strong></td>
                                            <td>${user.email ?: "N/A"}</td>
                                            <td>${user.phone ?: "N/A"}</td>
                                            <td><span class="status-badge ${if (user.isActive) "status-confirmed" else "status-cancelled"}">${if (user.isActive) "Active" else "Inactive"}</span></td>
                                            <td>N/A</td>
                                            <td>
                                                <button class="btn btn-small btn-secondary edit-user-btn" data-id="${user.id}">Edit</button>
                                                <button class="btn btn-small btn-danger delete-user-btn" data-id="${user.id}">Delete</button>
                                            </td>
                                        </tr>
                                        """.trimIndent()
                                    }}
                                </tbody>
                            </table>
                        </div>
                    """.trimIndent()
                    
                    // Add event listeners
                    users.forEach { user ->
                        container.querySelector(".edit-user-btn[data-id='${user.id}']")?.addEventListener("click", { _: Event ->
                            showEditUserForm(user)
                        })
                        
                        container.querySelector(".delete-user-btn[data-id='${user.id}']")?.addEventListener("click", { _: Event ->
                            if (window.confirm("Are you sure you want to delete user ${user.username}?")) {
                                val scope = MainScope()
                                scope.launch {
                                    val apiService = ApiServiceFactory.create()
                                    val deleteResponse = apiService.deleteAgriDeptUser(user.id)
                                    if (deleteResponse.success) {
                                        loadUsers()
                                        alert("User deleted successfully")
                                    } else {
                                        alert("Failed to delete user: ${deleteResponse.error ?: "Unknown error"}")
                                    }
                                }
                            }
                        })
                    }
                }
            } else {
                listDiv.innerHTML = "<p class='error'>Error loading users: ${response.error}</p>"
            }
        }
    }
    
    fun showAddUserForm() {
        val formContainer = document.createElement("div") as HTMLElement
        formContainer.className = "modal-overlay"
        formContainer.style.cssText = """
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.5);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 1000;
        """.trimIndent()
        
        formContainer.innerHTML = """
            <div class="form" style="background: white; padding: 2.5rem; border-radius: 20px; max-width: 500px; width: 90%;">
                <h2 style="margin-bottom: 1.5rem;">Create New Agri Dept User</h2>
                <form id="create-user-form">
                    <div class="form-group">
                        <label for="new-username">Username *</label>
                        <input type="text" id="new-username" name="new-username" required />
                    </div>
                    <div class="form-group">
                        <label for="new-password">Password *</label>
                        <input type="password" id="new-password" name="new-password" required />
                    </div>
                    <div class="form-group">
                        <label for="new-email">Email</label>
                        <input type="email" id="new-email" name="new-email" />
                    </div>
                    <div class="form-group">
                        <label for="new-phone">Phone</label>
                        <input type="tel" id="new-phone" name="new-phone" />
                    </div>
                    <div id="form-error" class="error-message" style="display: none;"></div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Create User</button>
                        <button type="button" id="cancel-create-btn" class="btn btn-secondary">Cancel</button>
                    </div>
                </form>
            </div>
        """.trimIndent()
        
        document.body?.appendChild(formContainer)
        
        val form = formContainer.querySelector("#create-user-form")?.asHTMLFormElement()
        form?.addEventListener("submit", { event: Event ->
            event.preventDefault()
            
            val scope = MainScope()
            scope.launch {
                val apiService = ApiServiceFactory.create()
                val username = formContainer.querySelector("#new-username")?.asHTMLInputElement()?.value ?: ""
                val password = formContainer.querySelector("#new-password")?.asHTMLInputElement()?.value ?: ""
                val email = formContainer.querySelector("#new-email")?.asHTMLInputElement()?.value?.ifEmpty { null }
                val phone = formContainer.querySelector("#new-phone")?.asHTMLInputElement()?.value?.ifEmpty { null }
                
                val response = apiService.createAgriDeptUser(models.CreateAgriDeptUserRequest(
                    username = username,
                    password = password,
                    email = email,
                    phone = phone
                ))
                
                if (response.success) {
                    document.body?.removeChild(formContainer)
                    loadUsers()
                    alert("User created successfully!")
                } else {
                    val errorDiv = formContainer.querySelector("#form-error") as HTMLElement
                    errorDiv.textContent = response.error ?: "Failed to create user"
                    errorDiv.style.display = "block"
                }
            }
        })
        
        formContainer.querySelector("#cancel-create-btn")?.addEventListener("click", { _: Event ->
            document.body?.removeChild(formContainer)
        })
    }
    
    container.querySelector("#add-user-btn")?.addEventListener("click", { _: Event ->
        showAddUserForm()
    })
    
    loadUsers()
    
    return container
}

