package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.access.CallerAccess
import io.github.velosobr.menulabs.common.access.StoreAccess
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.core.env.Environment
import org.springframework.core.env.Profiles
import org.springframework.security.authorization.AuthorizationDecision
import org.springframework.security.authorization.AuthorizationManager
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.web.access.intercept.RequestAuthorizationContext
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID
import java.util.function.Supplier

@Component
class MemberStoreAccess(
    properties: AuthProperties,
    environment: Environment,
    private val sessionRepository: SessionRepository,
    private val storeMemberRepository: StoreMemberRepository,
) : StoreAccess, AuthorizationManager<RequestAuthorizationContext> {

    private val checksMembers = properties.storeAccessCheck

    init {
        check(checksMembers || environment.acceptsProfiles(Profiles.of("local"))) {
            "Without menulabs.auth.store-access-check, anyone reads the orders of any store. Only the local profile can turn it off."
        }
    }

    override fun authorize(caller: Supplier<out Authentication?>, context: RequestAuthorizationContext): AuthorizationDecision {
        if (!checksMembers) return AuthorizationDecision(true)
        val token = caller.get()?.principal as? Jwt
        val storeId = parseStoreId(context.variables["storeId"])
        return AuthorizationDecision(token != null && storeId != null && storeMemberRepository.existsMember(token.userId, storeId))
    }

    override fun ofCurrentCaller(storeId: StoreId): CallerAccess {
        if (!checksMembers) return CallerAccess { true }
        val token = SecurityContextHolder.getContext().authentication?.principal as? Jwt ?: return CallerAccess { false }
        return CallerAccess {
            sessionRepository.existsActiveSession(token.sessionId, token.userId, Instant.now()) &&
                storeMemberRepository.existsMember(token.userId, storeId)
        }
    }

    private fun parseStoreId(value: String?): StoreId? =
        try {
            value?.let { StoreId(UUID.fromString(it)) }
        } catch (_: IllegalArgumentException) {
            null
        }
}
