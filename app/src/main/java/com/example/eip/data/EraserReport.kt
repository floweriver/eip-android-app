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

    /**
     * mailto 無法代為附加檔案，影片必須由使用者自己在郵件 App 裡附上，所以草稿裡
     * 要寫明——忘了附影片就不符合獎勵條件。
     */
    const val ATTACH_REMINDER =
        "Please attach your test video before sending \u2014 the reward requires it."

    /** 組出信件內文：只放使用者自己填的欄位，加一行附影片提醒。必填不全回傳 null。 */
    fun body(tablet: String, app: String, result: Result?): String? {
        val model = tablet.trim()
        val noteApp = app.trim()
        if (model.isEmpty() || noteApp.isEmpty() || result == null) return null
        return "Tablet model: $model\nNote-taking app: $noteApp\nTail Eraser result: ${result.label}" +
            "\n\n" + ATTACH_REMINDER
    }
}
