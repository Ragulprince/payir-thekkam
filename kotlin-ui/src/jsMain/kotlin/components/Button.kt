package components

import org.w3c.dom.HTMLElement
import kotlinx.browser.document

fun createButton(
    text: String,
    onClick: () -> Unit,
    className: String = "btn"
): HTMLElement {
    val button = document.createElement("button") as HTMLElement
    button.textContent = text
    button.className = className
    button.onclick = { onClick() }
    return button
}

