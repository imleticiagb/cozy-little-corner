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
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.UResolvable
import com.intellij.psi.PsiClass
import org.jetbrains.uast.evaluateString

/** Princípio XV: Inter, Roboto e Montserrat são proibidas, inclusive como recurso ou por nome. */
class ForbiddenFontDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> =
        listOf(UQualifiedReferenceExpression::class.java, UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler = object : UElementHandler() {
        override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
            // R.font.roboto_regular, R.font.inter, ...
            val receiver = (node.receiver as? UResolvable)?.resolve() as? PsiClass ?: return
            if (receiver.name != "font" || receiver.containingClass?.name != "R") return
            val name = (node.resolvedName ?: return).lowercase()
            if (FORBIDDEN.any { name.startsWith(it) }) {
                context.report(ISSUE, node, context.getLocation(node), "Fonte proibida: use Cormorant Garamond, Nunito Sans ou Caveat.")
            }
        }

        override fun visitCallExpression(node: UCallExpression) {
            // Typeface.create("roboto", ...)
            if (node.methodName != "create") return
            val family = node.valueArguments.firstOrNull()?.evaluateString()?.lowercase() ?: return
            if (FORBIDDEN.any { family.startsWith(it) } || family == "sans-serif") {
                context.report(ISSUE, node, context.getLocation(node), "Fonte proibida: use Cormorant Garamond, Nunito Sans ou Caveat.")
            }
        }
    }

    companion object {
        private val FORBIDDEN = listOf("roboto", "inter", "montserrat")

        val ISSUE: Issue = Issue.create(
            id = "ForbiddenFont",
            briefDescription = "Fonte proibida",
            explanation = "Só Cormorant Garamond, Nunito Sans e Caveat (constituição, Sistema de Design e Princípio XV).",
            category = Category.CORRECTNESS,
            priority = 8,
            severity = Severity.ERROR,
            implementation = Implementation(ForbiddenFontDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
