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
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.USimpleNameReferenceExpression

/**
 * FR-132: nenhum texto em itálico. `FontStyle.Italic` em qualquer lugar do app é erro; como o
 * app só tem uma serifada (Cormorant) e as demais famílias não têm itálico empacotado, barrar o
 * estilo inteiro é o jeito simples de garantir a regra.
 */
class SerifItalicDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> = listOf(UQualifiedReferenceExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler = object : UElementHandler() {
        override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
            val selector = node.selector as? USimpleNameReferenceExpression ?: return
            if (selector.identifier != "Italic") return
            val receiver = node.receiver as? USimpleNameReferenceExpression ?: return
            if (receiver.identifier != "FontStyle") return
            context.report(ISSUE, node, context.getLocation(node), "Itálico não é usado no app (FR-132).")
        }
    }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "SerifItalic",
            briefDescription = "Texto em itálico",
            explanation = "Nenhum texto em fonte serifada fica em itálico (spec 002, FR-132); o app não usa itálico.",
            category = Category.CORRECTNESS,
            priority = 7,
            severity = Severity.ERROR,
            implementation = Implementation(SerifItalicDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
