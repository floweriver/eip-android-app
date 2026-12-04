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
                "Tablet model: Pixel Tablet\nNote-taking app: Notes & PDF\nTail Eraser result: ${result.label}",
                EraserReport.body(" Pixel Tablet ", " Notes & PDF ", result)
            )
        }
        assertEquals("service-us@lemeng.com.tw", EraserReport.RECIPIENT)
    }

    @Test fun onlyModelsWithPositiveEvidenceAppearPublicly() {
        assertEquals(setOf("Google Pixel Tablet", "Amazon Fire Max 11"),
            EraserAppSupport.publicDevices.map { it.name }.toSet())
        assertEquals(4, EraserAppSupport.devices.size)
    }
}
