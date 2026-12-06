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
import org.jetbrains.uast.UImportStatement

/** Princípios VIII e XV: nenhum componente do Material (ADR 0002). */
class MaterialImportDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> = listOf(UImportStatement::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler = object : UElementHandler() {
        override fun visitImportStatement(node: UImportStatement) {
            val imported = node.importReference?.asRenderString().orEmpty()
            if (imported.startsWith("androidx.compose.material")) {
                context.report(ISSUE, node, context.getLocation(node), "Material é proibido: use os componentes de `core/theme/components`.")
            }
        }
    }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "MaterialImport",
            briefDescription = "Import de Material",
            explanation = "O Diário Jaque usa só o SketchbookTheme; Material traz Roboto, ripple e pílulas.",
            category = Category.CORRECTNESS,
            priority = 8,
            severity = Severity.ERROR,
            implementation = Implementation(MaterialImportDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
