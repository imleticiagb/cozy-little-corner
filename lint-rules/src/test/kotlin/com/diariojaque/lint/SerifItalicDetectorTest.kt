package com.diariojaque.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Issue

class SerifItalicDetectorTest : LintDetectorTest() {

    override fun getDetector(): Detector = SerifItalicDetector()

    override fun getIssues(): List<Issue> = listOf(SerifItalicDetector.ISSUE)

    private val fontStub = kotlin(
        """
        package androidx.compose.ui.text.font
        class FontStyle(val value: Int) { companion object { val Normal = FontStyle(0); val Italic = FontStyle(1) } }
        """,
    ).indented()

    fun testItalicIsAnError() {
        lint().allowMissingSdk().files(
            fontStub,
            kotlin(
                """
                package com.diariojaque.feature.home
                import androidx.compose.ui.text.font.FontStyle
                val style = FontStyle.Italic
                """,
            ).indented(),
        ).run().expectErrorCount(1)
    }

    fun testNormalIsClean() {
        lint().allowMissingSdk().files(
            fontStub,
            kotlin(
                """
                package com.diariojaque.feature.home
                import androidx.compose.ui.text.font.FontStyle
                val style = FontStyle.Normal
                """,
            ).indented(),
        ).run().expectClean()
    }
}
