package pages

import org.w3c.dom.HTMLElement
import kotlinx.browser.document

// Legacy page - not used in admin portal
// Keeping for reference but not actively used
fun renderUsersPage(): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "page-container"
    
    val heading = document.createElement("h1") as HTMLElement
    heading.textContent = "Users (Legacy Page)"
    
    val message = document.createElement("p") as HTMLElement
    message.textContent = "This is a legacy page. Use the admin portal for user management."
    
    container.appendChild(heading)
    container.appendChild(message)
    
    return container
}

