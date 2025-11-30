package com.example.appvidasalud.utils

fun translateToSpanish(text: String): String {

    val dictionary = mapOf(
        "walk" to "caminar",
        "walking" to "caminar",
        "water" to "agua",
        "sleep" to "dormir",
        "healthy" to "saludable",
        "exercise" to "ejercicio",
        "food" to "comida",
        "drink" to "beber",
        "stretch" to "estirarte",
        "calm" to "calmarte",
        "breathe" to "respirar",
        "relax" to "relajarte"
    )

    var translated = text

    dictionary.forEach { (eng, esp) ->
        translated = translated.replace(eng, esp, ignoreCase = true)
    }

    return translated
}
