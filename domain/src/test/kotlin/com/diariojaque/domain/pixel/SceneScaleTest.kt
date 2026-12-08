package com.diariojaque.domain.pixel

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SceneScaleTest {
    @ParameterizedTest
    @CsvSource("200,2", "288,2", "431,2", "432,3", "600,4")
    fun contractTable(widthDp: Int, scale: Int) {
        assertEquals(scale, SceneScale.fit(widthDp))
    }
}
