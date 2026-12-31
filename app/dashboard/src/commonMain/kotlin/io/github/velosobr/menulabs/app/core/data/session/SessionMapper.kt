package io.github.velosobr.menulabs.app.core.data.session

import io.github.velosobr.menulabs.app.core.domain.session.IssuedTokens
import io.github.velosobr.menulabs.app.core.domain.session.StoredSession

internal fun SessionDto.toDomain() = IssuedTokens(accessToken, refreshToken)

internal fun StoredSessionDto.toDomain() = StoredSession(refreshToken, storeId)

internal fun StoredSession.toDto() = StoredSessionDto(refreshToken, storeId)
