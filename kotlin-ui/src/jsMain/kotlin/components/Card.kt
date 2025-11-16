package components

import org.w3c.dom.HTMLElement
import kotlinx.browser.document

fun createCard(
    title: String,
    content: String,
    className: String = "card"
): HTMLElement {
    val card = document.createElement("div") as HTMLElement
    card.className = className
    
    val titleElement = document.createElement("h2") as HTMLElement
    titleElement.textContent = title
    
    val contentElement = document.createElement("p") as HTMLElement
    contentElement.textContent = content
    
    card.appendChild(titleElement)
    card.appendChild(contentElement)
    
    return card
}

