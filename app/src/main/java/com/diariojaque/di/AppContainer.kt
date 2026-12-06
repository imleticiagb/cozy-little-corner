package com.diariojaque.di

import android.content.Context
import java.time.Clock

/**
 * Injeção de dependências manual (research.md §R15). Cada fase acrescenta aqui os repositórios
 * que cria; as telas recebem o contêiner pela fábrica do ViewModel.
 */
class AppContainer(val context: Context, val clock: Clock = Clock.systemDefaultZone())
