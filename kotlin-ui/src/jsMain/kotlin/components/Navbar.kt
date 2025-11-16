package components

import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.events.Event
import kotlinx.browser.document
import utils.Router

fun createNavbar(router: Router): HTMLElement {
    val navbar = document.createElement("nav") as HTMLElement
    navbar.className = "navbar"
    
    val homeLink = createNavLink("Home", "/") {
        router.navigate("/")
    }
    
    val aboutLink = createNavLink("About", "/about") {
        router.navigate("/about")
    }
    
    val usersLink = createNavLink("Users", "/users") {
        router.navigate("/users")
    }
    
    navbar.appendChild(homeLink)
    navbar.appendChild(aboutLink)
    navbar.appendChild(usersLink)
    
    return navbar
}

private fun createNavLink(text: String, href: String, onClick: () -> Unit): HTMLElement {
    val link = document.createElement("a") as HTMLAnchorElement
    link.textContent = text
    link.href = href
    link.className = "nav-link"
    link.onclick = { event: Event ->
        event.preventDefault()
        onClick()
    }
    return link
}

