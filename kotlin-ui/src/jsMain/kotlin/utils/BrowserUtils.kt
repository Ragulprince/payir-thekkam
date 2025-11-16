package utils

import kotlinx.browser.window
import org.w3c.dom.Element
import org.w3c.dom.HTMLFormElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.HTMLSelectElement
import org.w3c.dom.events.Event

fun alert(message: String) {
    window.alert(message)
}

fun prompt(message: String, defaultText: String = ""): String? {
    return window.prompt(message, defaultText)
}

// Type-safe DOM element getters
fun Element?.asHTMLElement(): org.w3c.dom.HTMLElement? = this as? org.w3c.dom.HTMLElement
fun Element?.asHTMLInputElement(): HTMLInputElement? = this as? HTMLInputElement
fun Element?.asHTMLFormElement(): HTMLFormElement? = this as? HTMLFormElement
fun Element?.asHTMLSelectElement(): HTMLSelectElement? = this as? HTMLSelectElement

