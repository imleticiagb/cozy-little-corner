package com.diariojaque.feature

import com.diariojaque.core.database.SyncTriggers
import com.diariojaque.core.database.entity.SyncKind
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Spec 004 T024: o Firebase só existe em `core/cloud`; diário e medicamentos não têm caminho para a
 * nuvem; nenhum analytics, Crashlytics, mensagens ou anúncios no app (FR-331, FR-341).
 */
class CloudArchitectureTest {
    private val main = File("src/main/java")
    private val sources = main.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

    @Test
    fun onlyCoreCloudTouchesTheSdk() {
        val sdk = Regex("^import (com\\.google\\.firebase|androidx\\.credentials|com\\.google\\.android\\.libraries\\.identity)")
        val bad = sources.filterNot { it.path.replace('\\', '/').contains("/core/cloud/") }
            .flatMap { f -> f.readLines().filter { sdk.containsMatchIn(it) }.map { "${f.path}: $it" } }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun diaryAndMedicationsHaveNoWayToTheCloud() {
        val kinds = SyncKind.entries.map { it.name }
        assertTrue(kinds.toString(), kinds.none { it.startsWith("DIARY") || it.startsWith("MEDICATION") || it.startsWith("NOTEBOOK") })
        val tables = SyncTriggers.syncedTables
        assertTrue(tables.toString(), tables.none { it.startsWith("diary") || it.startsWith("medication") })
    }

    @Test
    fun noTrackingLibraries() {
        listOf(
            "com.google.firebase.analytics.FirebaseAnalytics",
            "com.google.firebase.crashlytics.FirebaseCrashlytics",
            "com.google.firebase.messaging.FirebaseMessaging",
            "com.google.android.gms.ads.MobileAds",
        ).forEach { name ->
            val present = runCatching { Class.forName(name) }.isSuccess
            assertTrue("$name não pode estar no app", !present)
        }
    }
}
