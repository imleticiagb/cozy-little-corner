package com.diariojaque.domain.social

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class FriendCodeTest {
    @Test
    fun generatesEightSymbolsWithoutConfusableLetters() {
        repeat(200) {
            val code = FriendCode.generate(Random(it))
            assertEquals(8, code.length)
            assertTrue(code.none { c -> c in "ILOU" }, code)
        }
    }

    @Test
    fun normalizesWhatPeopleType() {
        assertEquals("ABCDEF12", FriendCode.normalize(" abcd-ef12 "))
        assertEquals("01101234", FriendCode.normalize("OIL0-1234"))
        assertNull(FriendCode.normalize("ABC"))
        assertNull(FriendCode.normalize("ABCDEFGU"))
        assertEquals("ABCD-EF12", FriendCode.display("ABCDEF12"))
    }
}

class NicknameTest {
    @Test
    fun validatesLengthAndLines() {
        assertEquals("Leti B", Nickname.validate("  Leti   B "))
        assertNull(Nickname.validate("   "))
        assertNull(Nickname.validate("a".repeat(31)))
        assertEquals("a".repeat(30), Nickname.validate("a".repeat(30)))
        assertNull(Nickname.validate("Leti\nB"))
    }

    @Test
    fun suggestsTheFirstName() {
        assertEquals("Letícia", Nickname.suggestFrom("Letícia Gonçalves Batista"))
        assertEquals("Amiga", Nickname.suggestFrom(null))
        assertEquals("Amiga", Nickname.suggestFrom("  "))
        assertEquals(30, Nickname.suggestFrom("x".repeat(40)).length)
    }
}

class ContactQueryTest {
    @Test
    fun codeOrEmail() {
        assertEquals(ContactQuery.Code("ABCDEF12"), ContactQuery.parse("abcd ef12"))
        val a = ContactQuery.parse("Amiga@Example.com ")
        val b = ContactQuery.parse("amiga@example.com")
        assertTrue(a is ContactQuery.Email)
        assertEquals(a, b)
        assertEquals(64, (a as ContactQuery.Email).hashHex.length)
        assertTrue("amiga" !in a.hashHex, "o e-mail não aparece no hash")
        assertEquals(ContactQuery.Invalid, ContactQuery.parse("abc"))
        assertEquals(ContactQuery.Invalid, ContactQuery.parse("sem@ponto"))
    }
}

class PairIdTest {
    @Test
    fun sameOnBothSides() {
        assertEquals(PairId.of("b", "a"), PairId.of("a", "b"))
        assertEquals("a_b", PairId.of("b", "a"))
    }
}

class FriendshipStateTest {
    @Test
    fun blockWinsThenFriendshipThenRequests() {
        val r = RelationIds(friends = setOf("f", "x"), sent = setOf("s", "x"), received = setOf("r"), blocked = setOf("x"))
        assertEquals(FriendshipState.BLOCKED_BY_ME, r.stateOf("x"))
        assertEquals(FriendshipState.FRIENDS, r.stateOf("f"))
        assertEquals(FriendshipState.REQUEST_RECEIVED, r.stateOf("r"))
        assertEquals(FriendshipState.REQUEST_SENT, r.stateOf("s"))
        assertEquals(FriendshipState.NONE, r.stateOf("ninguém"))
    }
}
