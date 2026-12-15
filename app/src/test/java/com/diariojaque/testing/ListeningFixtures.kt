package com.diariojaque.testing

import com.diariojaque.core.listening.NowPlaying
import com.diariojaque.domain.music.PlayingTrack
import kotlinx.coroutines.runBlocking
import java.time.Duration

val ivyTrack = PlayingTrack("Ivy", "Frank Ocean", "Blonde", 249_000)
val hiddenPlaceTrack = PlayingTrack("Hidden Place", "Björk", "Vespertine", 328_000)
val singleTrack = PlayingTrack("Faixa Solta", "Single Avulso", null, 180_000)

/** Histórico local de exemplo (só testes): 2 × Ivy, 1 × Hidden Place, 1 faixa sem álbum. */
fun TestEnv.seedListens() = runBlocking {
    listening.record(ivyTrack)
    advance(Duration.ofMinutes(10))
    listening.record(singleTrack)
    advance(Duration.ofMinutes(10))
    listening.record(hiddenPlaceTrack)
    advance(Duration.ofMinutes(10))
    listening.record(ivyTrack)
    advance(Duration.ofMinutes(30))
}

val playingIvy = NowPlaying(ivyTrack, playing = true)
