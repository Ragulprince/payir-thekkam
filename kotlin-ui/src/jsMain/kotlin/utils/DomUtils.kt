package utils

import org.w3c.dom.HTMLElement
import kotlinx.browser.document

/**
 * Utility functions for DOM manipulation
 */

fun getElementById(id: String): HTMLElement? {
    return document.getElementById(id) as? HTMLElement
}

fun createElement(tag: String, className: String? = null): HTMLElement {
    val element = document.createElement(tag) as HTMLElement
    className?.let { element.className = it }
    return element
}

fun createTextElement(tag: String, text: String, className: String? = null): HTMLElement {
    val element = createElement(tag, className)
    element.textContent = text
    return element
}

fun clearElement(element: HTMLElement) {
    element.innerHTML = ""
}

