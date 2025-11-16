package utils

fun jsonOf(vararg pairs: Pair<String, Any>): dynamic {
    val obj: dynamic = js("{}")
    pairs.forEach { (key, value) ->
        obj[key] = value
    }
    return obj
}

