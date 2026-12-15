package com.diariojaque.core.data

import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.domain.gamification.DenyReason
import com.diariojaque.domain.gamification.RewardDecision
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SelfCareRepositoryTest {
    private val env = TestEnv()
    private val repo = env.selfCare
    private val today get() = env.time.todayDate()

    @After
    fun tearDown() = env.close()

    @Test
    fun seedCreatesFirstPetAndInitialItems() = runBlocking {
        env.seeder.seedIfNeeded()
        env.seeder.seedIfNeeded()
        val p = repo.progress.first()
        assertEquals(0, p.totalXp)
        assertEquals(1, p.level)
        assertEquals(13, p.pets.size)
        assertEquals(listOf(1), p.pets.filter { it.unlocked }.map { it.def.id })
        assertEquals("Musgo", p.activePet?.name)
        assertEquals(75, p.activePet?.vitals?.hunger)
        // 4 itens por XP e 2 do nível 1; os 4 iniciais já vêm arrumados no quarto.
        assertEquals(6, p.items.size)
        assertEquals(4, p.items.count { it.placed })
        assertTrue(env.settings.current().catalogSeeded)
    }

    @Test
    fun sameKeyGrantsOnce() = runBlocking {
        env.seeder.seedIfNeeded()
        val first = repo.grant(XpSource.DOSE, "dose:1:$today:08:00", today)
        val second = repo.grant(XpSource.DOSE, "dose:1:$today:08:00", today)
        assertEquals(15, first.granted)
        assertEquals(RewardDecision.Denied(DenyReason.ALREADY_GRANTED), second.decision)
        assertEquals(15, repo.progress.first().totalXp)
    }

    @Test
    fun crossingOneHundredFiftyUnlocksSecondPet() = runBlocking {
        env.seeder.seedIfNeeded()
        // 9 doses × 15 = 135; mais 1 = 150.
        repeat(9) { repo.grant(XpSource.DOSE, "dose:$it", today) }
        val outcome = repo.grant(XpSource.DOSE, "dose:last", today)
        assertEquals(150, outcome.totalXp)
        assertEquals(listOf(2), outcome.newPets)
        val p = repo.progress.first()
        assertTrue(p.pets.first { it.def.id == 2 }.unlocked)
        assertEquals(listOf(2), p.pendingAnnouncements.map { it.def.id })
        repo.markUnlockAnnounced(2)
        assertTrue(repo.progress.first().pendingAnnouncements.isEmpty())
    }

    @Test
    fun careAlwaysAppliesButXpRespectsCooldown() = runBlocking {
        env.seeder.seedIfNeeded()
        val first = repo.care(CareAction.FEED)
        env.advance(Duration.ofMinutes(5))
        val second = repo.care(CareAction.FEED)
        assertEquals(10, first.granted)
        assertEquals(DenyReason.COOLDOWN, (second.decision as RewardDecision.Denied).reason)
        assertEquals(100, repo.progress.first().activePet?.vitals?.hunger)
        env.advance(Duration.ofMinutes(30))
        assertEquals(10, repo.care(CareAction.FEED).granted)
    }

    @Test
    fun failedOuterTransactionRollsBackXp() = runBlocking {
        env.seeder.seedIfNeeded()
        runCatching {
            env.db.withTransaction {
                repo.grant(XpSource.MEAL, "meal:9", today)
                error("falha simulada depois de conceder XP")
            }
        }
        assertEquals(0, repo.progress.first().totalXp)
        assertFalse(env.db.progressDao().isGranted(XpSource.MEAL, "meal:9"))
    }

    @Test
    fun decayAfterThirtyDaysStopsAtFloor() = runBlocking {
        env.seeder.seedIfNeeded()
        repeat(3) { repo.grant(XpSource.DIARY, "diary:$it", today) }
        env.advance(Duration.ofDays(30))
        repo.applyDecay(env.time.now())
        val p = repo.progress.first()
        assertEquals(50, p.activePet?.vitals?.mood)
        assertEquals(45, p.totalXp)
    }

    @Test
    fun placeOnlyUnlockedItemsInsideTheirArea() = runBlocking {
        env.seeder.seedIfNeeded()
        assertTrue(repo.placeItem("room_xp_monstera", 0.3f, 0.1f).isSuccess)
        val monstera = repo.progress.first().items.first { it.itemId == "room_xp_monstera" }
        assertEquals(140f / 256, monstera.y!!, 1e-4f) // planta de chão: volta para o chão
        assertTrue(repo.placeItem("room_xp_shelf", 0.3f, 0.9f).isSuccess)
        val shelf = repo.progress.first().items.first { it.itemId == "room_xp_shelf" }
        assertEquals(124f / 256, shelf.y!!, 1e-4f) // prateleira é de parede
        assertTrue(repo.placeItem("room_lv_heart_frame", 0.5f, 0.9f).isSuccess)
        val frame = repo.progress.first().items.first { it.itemId == "room_lv_heart_frame" }
        assertEquals(124f / 256, frame.y!!, 1e-4f) // quadro é de parede
        assertTrue(repo.placeItem("room_xp_macrame", 0.3f, 0.7f).isFailure) // ainda bloqueado
        assertTrue(repo.removeItem("room_xp_candles").isSuccess)
        assertEquals(null, repo.progress.first().items.first { it.itemId == "room_xp_candles" }.x)
    }

    @Test
    fun activePetMustBeUnlockedAndNameValidated() = runBlocking {
        env.seeder.seedIfNeeded()
        assertTrue(repo.setActivePet(2).isFailure)
        assertTrue(repo.renamePet(1, "  ").isFailure)
        assertTrue(repo.renamePet(1, "x".repeat(25)).isFailure)
        assertTrue(repo.renamePet(1, "Musguinho").isSuccess)
        assertEquals("Musguinho", repo.progress.first().activePet?.name)
    }
}
