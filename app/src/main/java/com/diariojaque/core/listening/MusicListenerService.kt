package com.diariojaque.core.listening

import android.content.ComponentName
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.diariojaque.DiarioJaqueApp
import com.diariojaque.domain.music.PlayingTrack

/**
 * Escuta o que os players de música informam (spec 003 US3; ADR 0013). O Android só entrega as
 * sessões de mídia a quem tem "Acesso a notificações"; o conteúdo das notificações é ignorado e
 * nunca guardado. Só título, artista, álbum, duração e a capa da música chegam ao [ListeningRecorder].
 */
class MusicListenerService : NotificationListenerService() {
    private val handler = Handler(Looper.getMainLooper())
    private var sessions: MediaSessionManager? = null
    private val controllers = mutableMapOf<MediaController, MediaController.Callback>()

    private val recorder: ListeningRecorder
        get() = (application as DiarioJaqueApp).container.listeningRecorder

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { list -> watch(list.orEmpty()) }

    override fun onListenerConnected() {
        val manager = getSystemService(MediaSessionManager::class.java) ?: return
        sessions = manager
        val component = ComponentName(this, MusicListenerService::class.java)
        runCatching {
            manager.addOnActiveSessionsChangedListener(sessionsListener, component, handler)
            watch(manager.getActiveSessions(component))
        }
    }

    override fun onListenerDisconnected() {
        runCatching { sessions?.removeOnActiveSessionsChangedListener(sessionsListener) }
        watch(emptyList())
        sessions = null
    }

    /** O conteúdo das notificações não é lido. */
    override fun onNotificationPosted(sbn: StatusBarNotification?) = Unit

    private fun watch(list: List<MediaController>) {
        controllers.forEach { (controller, callback) -> controller.unregisterCallback(callback) }
        controllers.clear()
        list.forEach { controller ->
            val callback = object : MediaController.Callback() {
                override fun onMetadataChanged(metadata: MediaMetadata?) = evaluate()
                override fun onPlaybackStateChanged(state: PlaybackState?) = evaluate()
                override fun onSessionDestroyed() = evaluate()
            }
            controller.registerCallback(callback, handler)
            controllers[controller] = callback
        }
        evaluate()
    }

    /** O último player que tocou: continua valendo enquanto está pausado. */
    private var lastPlayer: String? = null

    /**
     * Vale o player que está tocando; se nenhum toca, o último que tocou (pausado), para a pausa
     * não zerar a contagem. Sessões sem música (ex.: a do telefone) são ignoradas.
     */
    private fun evaluate() {
        val withMusic = controllers.keys.filter { it.metadata?.toTrack() != null }
        val active = withMusic.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: withMusic.firstOrNull { it.packageName == lastPlayer }
            ?: withMusic.firstOrNull()
        val playing = active?.playbackState?.state == PlaybackState.STATE_PLAYING
        if (playing) lastPlayer = active?.packageName
        val metadata = active?.metadata
        recorder.onUpdate(metadata?.toTrack(), playing, metadata?.art())
    }

    /** A capa que o player mandou junto com a música (nunca a da notificação). */
    private fun MediaMetadata.art() =
        getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

    private fun MediaMetadata.toTrack(): PlayingTrack? {
        val title = getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
        val artist = (getString(MediaMetadata.METADATA_KEY_ARTIST) ?: getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST))?.trim().orEmpty()
        if (title.isEmpty() || artist.isEmpty()) return null
        return PlayingTrack(
            title = title,
            artist = artist,
            album = getString(MediaMetadata.METADATA_KEY_ALBUM)?.trim()?.ifEmpty { null },
            durationMs = getLong(MediaMetadata.METADATA_KEY_DURATION).takeIf { it > 0 },
        )
    }
}
