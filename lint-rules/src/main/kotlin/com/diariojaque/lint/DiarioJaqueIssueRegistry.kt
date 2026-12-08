package com.diariojaque.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.detector.api.Issue

/** Regras do design system do app (constituição, Princípios VIII, IX e XV). */
class DiarioJaqueIssueRegistry : IssueRegistry() {
    override val issues: List<Issue> = listOf(
        DesignTokenLiteralDetector.ISSUE,
        MaterialImportDetector.ISSUE,
        ForbiddenFontDetector.ISSUE,
        SerifItalicDetector.ISSUE,
    )
    override val api: Int = CURRENT_API
    override val vendor: Vendor = Vendor(vendorName = "Diário Jaque")
}
