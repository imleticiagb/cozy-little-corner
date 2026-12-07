package com.diariojaque.performance

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.DiaryQuery
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.YearMonth

/** Dois anos de diário (SC-006): calendário e filtro por dia em menos de 1 s. A busca com 500 obras (SC-005) está em MediaAndDiaryScreensTest. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class LargeDataTest {
    private val env = TestEnv()

    @After
    fun tearDown() = env.close()

    @Test
    fun twoYearsOfDiaryStayFast() = runBlocking {
        val dao = env.db.diaryDao()
        val now = env.time.now()
        val today = env.today
        (0 until 730).forEach { d ->
            val day = today.minusDays(d.toLong())
            repeat(2) { n ->
                dao.insert(
                    DiaryEntryEntity(
                        type = if (n == 0) DiaryEntryType.NOTE else DiaryEntryType.REMINDER, title = "Registro $d-$n",
                        date = day, createdDate = day, effectiveDate = day, createdAt = now, updatedAt = now,
                    ),
                )
            }
        }
        fun ms(block: suspend () -> Unit): Long = runBlocking {
            val start = System.nanoTime(); block(); (System.nanoTime() - start) / 1_000_000
        }
        val target = today.minusDays(400)
        var days = emptySet<java.time.LocalDate>()
        val calendarMs = ms { days = env.diary.daysWithEntries(YearMonth.from(target)).first() }
        var entries = 0
        val filterMs = ms { entries = env.diary.entries(DiaryQuery(day = target)).first().size }
        assertEquals(YearMonth.from(target).lengthOfMonth(), days.size)
        assertEquals(2, entries)
        assertTrue("calendário levou $calendarMs ms", calendarMs < 1000)
        assertTrue("filtro por dia levou $filterMs ms", filterMs < 1000)
    }
}
