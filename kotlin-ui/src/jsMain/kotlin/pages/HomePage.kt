package pages

import org.w3c.dom.HTMLElement
import kotlinx.browser.document
import components.createCard

fun renderHomePage(): HTMLElement {
    val container = document.createElement("div") as HTMLElement
    container.className = "page-container"
    
    val heading = document.createElement("h1") as HTMLElement
    heading.textContent = "Welcome to Kotlin UI"
    
    val card = createCard(
        title = "Getting Started",
        content = "This is a full-stack style Kotlin web application with components, pages, and services."
    )
    
    container.appendChild(heading)
    container.appendChild(card)
    
    return container
}

