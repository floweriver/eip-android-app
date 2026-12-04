package com.example.eip.data

import org.junit.Assert.*
import org.junit.Test

class EraserReportTest {
    @Test fun requiredFieldsMustBeComplete() {
        assertNull(EraserReport.body(" ", "Notes", EraserReport.Result.WORKS))
        assertNull(EraserReport.body("Tablet", " ", EraserReport.Result.WORKS))
        assertNull(EraserReport.body("Tablet", "Notes", null))
    }

    @Test fun eachChoiceProducesOnlyUserProvidedFields() {
        for (result in EraserReport.Result.entries) {
            assertEquals(
                "Tablet model: Pixel Tablet\nNote-taking app: Notes & PDF\n" +
                    "Tail Eraser result: ${result.label}\n\n${EraserReport.ATTACH_REMINDER}",
                EraserReport.body(" Pixel Tablet ", " Notes & PDF ", result)
            )
        }
        assertEquals("service-us@lemeng.com.tw", EraserReport.RECIPIENT)
    }

    @Test fun workingAndUnsupportedPartitionAllTestedDevices() {
        assertEquals(setOf("Google Pixel Tablet", "Amazon Fire Max 11"),
            EraserAppSupport.workingDevices.map { it.name }.toSet())
        assertEquals(setOf("Lenovo Chromebook Duet (2021)", "Acer Chromebook Spin 311"),
            EraserAppSupport.unsupportedDevices.map { it.name }.toSet())
        // 兩組必須剛好切完全部機型，不能有機型從表上消失
        assertEquals(EraserAppSupport.devices.size,
            EraserAppSupport.workingDevices.size + EraserAppSupport.unsupportedDevices.size)
        assertEquals(4, EraserAppSupport.devices.size)
    }
}
