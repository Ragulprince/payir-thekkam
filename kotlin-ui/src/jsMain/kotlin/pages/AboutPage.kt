package pages

import org.w3c.dom.HTMLElement
import kotlinx.browser.document

fun renderAboutPage(): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "page-container"
    
    val heading = document.createElement("h1") as HTMLElement
    heading.textContent = "About"
    
    val description = document.createElement("p") as HTMLElement
    description.textContent = "This application is built with Kotlin/JS and follows a React-like structure with components, pages, and services."
    
    container.appendChild(heading)
    container.appendChild(description)
    
    return container
}

