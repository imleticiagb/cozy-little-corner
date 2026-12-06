package com.diariojaque.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Issue

class DetectorsTest : LintDetectorTest() {

    override fun getDetector(): Detector = DesignTokenLiteralDetector()

    override fun getIssues(): List<Issue> = DiarioJaqueIssueRegistry().issues

    private val composeStubs: Array<TestFile> = arrayOf(
        kotlin(
            """
            package androidx.compose.ui.graphics
            class Color(val value: ULong) { companion object { val White = Color(1uL); val Black = Color(2uL) } }
            fun Color(color: Long): Color = Color(color.toULong())
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.ui.unit
            class Dp(val value: Float)
            val Int.dp: Dp get() = Dp(toFloat())
            val Double.dp: Dp get() = Dp(toFloat())
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.ui.text.font
            class FontFamily { companion object { val Default = FontFamily(); val SansSerif = FontFamily() } }
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.material3
            fun Text(text: String) {}
            """,
        ).indented(),
        kotlin(
            """
            package com.diariojaque
            object R { object font { const val roboto_regular = 1; const val caveat_regular = 2 } }
            """,
        ).indented(),
    )

    fun testLiteralsOutsideThemeAreErrors() {
        lint().allowMissingSdk().files(
            *composeStubs,
            kotlin(
                """
                package com.diariojaque.feature.home
                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.unit.dp
                import androidx.compose.ui.text.font.FontFamily
                import androidx.compose.material3.Text
                import com.diariojaque.R
                fun screen() {
                    val a = Color(0xFFF8F3E3)
                    val b = Color.White
                    val c = 16.dp
                    val d = FontFamily.SansSerif
                    val e = R.font.roboto_regular
                    Text("oi")
                }
                """,
            ).indented(),
        )
            // Importações são o próprio alvo de MaterialImport; os modos que reescrevem imports não se aplicam.
            .skipTestModes(TestMode.IMPORT_ALIAS, TestMode.FULLY_QUALIFIED, TestMode.TYPE_ALIAS)
            .run().expectErrorCount(6)
    }

    fun testThemePackageAndZeroAreAllowed() {
        lint().allowMissingSdk().files(
            *composeStubs,
            kotlin(
                """
                package com.diariojaque.core.theme
                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.unit.dp
                val paper = Color(0xFFF8F3E3)
                val gap = 24.dp
                """,
            ).indented(),
            kotlin(
                """
                package com.diariojaque.feature.home
                import androidx.compose.ui.unit.dp
                import com.diariojaque.R
                val none = 0.dp
                val font = R.font.caveat_regular
                """,
            ).indented(),
        ).run().expectClean()
    }
}
