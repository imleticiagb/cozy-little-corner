package com.diariojaque.domain.sync

import java.time.Instant

/** Versão de um registro de um lado (aparelho ou nuvem). */
data class Version(val updatedAt: Instant, val deleted: Boolean)

/** O que fazer com um registro na junção aparelho + nuvem (spec 004 FR-333). */
enum class MergeAction { NOTHING, APPLY_REMOTE, UPLOAD_LOCAL }

/** Vence a mudança mais recente; apagar conta como mudança; empate fica como está. */
object MergeRule {
    fun decide(local: Version?, remote: Version?): MergeAction = when {
        local == null && remote == null -> MergeAction.NOTHING
        local == null -> if (remote!!.deleted) MergeAction.NOTHING else MergeAction.APPLY_REMOTE
        remote == null -> MergeAction.UPLOAD_LOCAL
        remote.updatedAt > local.updatedAt -> MergeAction.APPLY_REMOTE
        local.updatedAt > remote.updatedAt -> MergeAction.UPLOAD_LOCAL
        else -> MergeAction.NOTHING
    }
}
