package com.diariojaque

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.diariojaque.core.icon.LauncherIcon
import com.diariojaque.core.media.ImageLoaderFactory
import com.diariojaque.di.AppContainer
import kotlinx.coroutines.launch

class DiarioJaqueApp : Application(), SingletonImageLoader.Factory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(AppVisibilityObserver())
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoaderFactory.create(context)

    /** Ao abrir ou voltar ao app: semeia o catálogo, aplica o decaimento e limpa exclusões. */
    private inner class AppVisibilityObserver : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            val c = container
            c.time.start(this@DiarioJaqueApp, c.appScope)
            c.appScope.launch {
                c.seeder.seedIfNeeded()
                c.selfCare.applyDecay(c.time.now())
                c.purger.purge(c.time.now())
            }
        }

        override fun onStop(owner: LifecycleOwner) {
            container.time.stop(this@DiarioJaqueApp)
            // Fora da tela é o momento seguro de trocar o ícone de dia/noite.
            LauncherIcon.sync(this@DiarioJaqueApp)
        }
    }
}
