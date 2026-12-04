package com.example.eip.data

/** Produces an editable compatibility report. The app never sends it directly. */
object EraserReport {
    const val RECIPIENT = "service-us@lemeng.com.tw"
    const val SUBJECT = "eiP Manager - Tail Eraser app support report"

    enum class Result(val label: String) {
        WORKS("Works"),
        DOES_NOT_WORK("Does not work"),
        NOT_SURE("Not sure")
    }

    fun body(tablet: String, app: String, result: Result?): String? {
        val model = tablet.trim()
        val noteApp = app.trim()
        if (model.isEmpty() || noteApp.isEmpty() || result == null) return null
        return "Tablet model: $model\nNote-taking app: $noteApp\nTail Eraser result: ${result.label}"
    }
}
