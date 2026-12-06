package com.diariojaque.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiMember
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UElement
import org.jetbrains.uast.ULiteralExpression
import org.jetbrains.uast.UPrefixExpression
import org.jetbrains.uast.UQualifiedReferenceExpression

/**
 * Princípio VIII: cores, fontes e medidas literais só podem existir no pacote do design system
 * (`com.diariojaque.core.theme`). Fora dele, telas usam `SketchTheme.palette`, `.typography`,
 * `.spacing` e `.sizes`.
 */
class DesignTokenLiteralDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> =
        listOf(UCallExpression::class.java, UQualifiedReferenceExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler? {
        val pkg = context.uastFile?.packageName.orEmpty()
        if (pkg.startsWith(THEME_PACKAGE)) return null
        return object : UElementHandler() {
            override fun visitCallExpression(node: UCallExpression) {
                if (node.methodName != "Color") return
                val owner = (node.resolve() as? PsiMember)?.containingClass?.qualifiedName.orEmpty()
                if (owner.startsWith("androidx.compose.ui.graphics.Color")) {
                    context.report(ISSUE, node, context.getLocation(node), "Cor literal fora do design system: use `SketchTheme.palette`.")
                }
            }

            override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
                val name = node.resolvedName ?: node.selector.asSourceString()
                val owner = (node.resolve() as? PsiMember)?.containingClass?.qualifiedName.orEmpty()
                when {
                    name in COLOR_CONSTANTS && owner.startsWith("androidx.compose.ui.graphics.Color") ->
                        context.report(ISSUE, node, context.getLocation(node), "Cor branca ou preta pura é proibida: use `SketchTheme.palette`.")

                    name in FONT_CONSTANTS && owner.startsWith("androidx.compose.ui.text.font.FontFamily") ->
                        context.report(ISSUE, node, context.getLocation(node), "Fonte do sistema proibida: use `SketchTheme.typography`.")

                    name in UNIT_PROPERTIES && isNonZeroLiteral(node.receiver) ->
                        context.report(ISSUE, node, context.getLocation(node), "Medida literal fora do design system: use `SketchTheme.spacing` ou `SketchTheme.sizes`.")
                }
            }
        }
    }

    private fun isNonZeroLiteral(element: UElement): Boolean {
        val literal = when (element) {
            is ULiteralExpression -> element
            is UPrefixExpression -> element.operand as? ULiteralExpression
            else -> null
        } ?: return false
        val value = literal.value as? Number ?: return false
        return value.toDouble() != 0.0
    }

    companion object {
        private const val THEME_PACKAGE = "com.diariojaque.core.theme"
        private val COLOR_CONSTANTS = setOf("White", "Black", "getWhite", "getBlack")
        private val FONT_CONSTANTS = setOf("Default", "SansSerif", "Serif", "Monospace", "Cursive",
            "getDefault", "getSansSerif", "getSerif", "getMonospace", "getCursive")
        private val UNIT_PROPERTIES = setOf("dp", "sp", "getDp", "getSp")

        val ISSUE: Issue = Issue.create(
            id = "DesignTokenLiteral",
            briefDescription = "Valor visual literal fora do design system",
            explanation = "Cores, fontes e medidas vêm dos tokens de `core/theme` (constituição, Princípio VIII).",
            category = Category.CORRECTNESS,
            priority = 8,
            severity = Severity.ERROR,
            implementation = Implementation(DesignTokenLiteralDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
