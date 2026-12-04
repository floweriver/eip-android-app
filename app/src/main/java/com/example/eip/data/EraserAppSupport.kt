// v1.0.0 | 2026-12-02 | Tail Eraser 的 app × 平板實測結果表
//
// changelog:
//   v1.0.0 | 2026-12-02 | 初版。資料來自使用者 2026-11-25 提供的實測矩陣。
//                         只收錄已實測的平板：未實測的機型整列不出現，因為
//                         空白不等於不支援，把它顯示成 Fail 等於對外宣告那
//                         些機型不能用。
package com.example.eip.data

import android.os.Build

/**
 * Tail Eraser（筆尾橡皮擦）能不能用，取決於第三方 app 與系統對 USI 抹除的支援，
 * 不是筆本身的設定——所以畫面上要講清楚，否則使用者會以為筆壞了。
 *
 * 這份表是靜態資料，隨 app 版本更新。app 沒有宣告 INTERNET 權限（這是官網 APK
 * 分發的信任論述之一，不要為了這張表加上去），因此無法線上更新：新增機型或
 * app 都得發一版。
 */
object EraserAppSupport {

    enum class Status(val label: String) {
        /** 實測可用。 */
        WORKS("Works"),
        /** 實測不支援筆尾抹除。 */
        NOT_SUPPORTED("Not supported"),
        /** 該平板上沒有這個 app，無從測試——和「測了不支援」是兩件事。 */
        NOT_AVAILABLE("App not available")
    }

    data class AppResult(val app: String, val status: Status)

    /**
     * @param identifiers `Build.DEVICE` / `MODEL` / `PRODUCT` 裡可能出現的識別字，
     *   全小寫比對。留空代表還沒確認這台的識別字：該列照樣顯示，只是不會被
     *   自動認成「目前這台」。
     */
    data class Device(
        val name: String,
        val identifiers: List<String>,
        val results: List<AppResult>
    )

    private fun results(
        squid: Status,
        keep: Status,
        oneNote: Status,
        sketchbook: Status
    ) = listOf(
        AppResult("Squid", squid),
        AppResult("Google Keep", keep),
        AppResult("OneNote", oneNote),
        AppResult("Sketchbook", sketchbook)
    )

    val devices: List<Device> = listOf(
        Device(
            name = "Google Pixel Tablet",
            identifiers = listOf("tangorpro", "pixel tablet"),
            results = results(Status.WORKS, Status.WORKS, Status.WORKS, Status.NOT_SUPPORTED)
        ),
        Device(
            name = "Amazon Fire Max 11",
            identifiers = listOf("kfsnwi"),
            results = results(
                Status.WORKS,
                // Fire OS 沒有 Google Play，Keep 裝不了
                Status.NOT_AVAILABLE,
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED
            )
        ),
        Device(
            // TODO 識別字未確認：待實機讀 Build.DEVICE / MODEL 後補上
            name = "Lenovo Chromebook Duet (2021)",
            identifiers = emptyList(),
            results = results(
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED
            )
        ),
        Device(
            // TODO 識別字未確認：待實機讀 Build.DEVICE / MODEL 後補上
            name = "Acer Chromebook Spin 311",
            identifiers = emptyList(),
            results = results(
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED,
                Status.NOT_SUPPORTED
            )
        )
    )

    /** Public list: only devices with at least one verified working app. */
    val publicDevices: List<Device> = devices.filter { device ->
        device.results.any { it.status == Status.WORKS }
    }

    /** 目前這台平板在表中的那一列；不在表中（或識別字還沒補）回傳 null。 */
    fun currentDevice(): Device? {
        val haystack = listOf(Build.DEVICE, Build.MODEL, Build.PRODUCT)
            .joinToString(" ") { it ?: "" }
            .lowercase()
        return publicDevices.firstOrNull { device ->
            device.identifiers.any { it.isNotEmpty() && haystack.contains(it) }
        }
    }
}
