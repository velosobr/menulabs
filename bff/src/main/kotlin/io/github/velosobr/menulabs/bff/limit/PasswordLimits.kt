package io.github.velosobr.menulabs.bff.limit

import io.github.velosobr.menulabs.bff.error.BackendProblems
import io.github.velosobr.menulabs.bff.error.ProblemCode
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import java.time.Duration
import java.util.Locale

@Component
class PasswordLimits(private val backendProblems: BackendProblems) {

    private val mistakesOfAccountInNetwork = RequestLimit(atOnce = 5, oneEvery = Duration.ofMinutes(1))
    private val mistakesOfAccount = RequestLimit(atOnce = 50, oneEvery = Duration.ofMinutes(1))
    private val signInsOfNetwork = RequestLimit(atOnce = 100, oneEvery = Duration.ofSeconds(10))
    private val registrationsOfNetwork = RequestLimit(atOnce = 20, oneEvery = Duration.ofMinutes(3))
    private val resetRequestsOfNetwork = RequestLimit(atOnce = 20, oneEvery = Duration.ofMinutes(3))
    private val invalidResetsOfNetwork = RequestLimit(atOnce = 20, oneEvery = Duration.ofMinutes(3))
    private val wrongConfirmations = RequestLimit(atOnce = 5, oneEvery = Duration.ofMinutes(1))

    fun <T> limitSignIn(network: String, email: String, signIn: () -> T): T {
        val account = email.trim().lowercase(Locale.ROOT)
        return mistakesOfAccountInNetwork.countOnly(ProblemCode.INVALID_CREDENTIALS, network, account) {
            mistakesOfAccount.countOnly(ProblemCode.INVALID_CREDENTIALS, account) {
                signInsOfNetwork.spendOrRefuse(network)
                signIn()
            }
        }
    }

    fun <T> limitRegistration(network: String, register: () -> T): T =
        registrationsOfNetwork.countOnly(ProblemCode.EMAIL_UNAVAILABLE, network, countsSuccess = true, action = register)

    fun limitResetRequest(network: String, request: () -> Unit) =
        resetRequestsOfNetwork.countOnly(mistake = null, network, countsSuccess = true, action = request)

    fun limitReset(network: String, reset: () -> Unit) =
        invalidResetsOfNetwork.countOnly(ProblemCode.RESET_TOKEN_INVALID, network, action = reset)

    fun <T> limitConfirmation(accountId: String, confirm: () -> T): T =
        wrongConfirmations.countOnly(ProblemCode.INVALID_CREDENTIALS, accountId, action = confirm)

    private fun <T> RequestLimit.countOnly(
        mistake: ProblemCode?,
        vararg key: String,
        countsSuccess: Boolean = false,
        action: () -> T,
    ): T {
        spendOrRefuse(*key)
        var counts = false
        try {
            return action().also { counts = countsSuccess }
        } catch (ex: HttpClientErrorException) {
            counts = mistake != null && backendProblems.problemOf(ex)?.code == mistake
            throw ex
        } finally {
            if (!counts) giveBack(*key)
        }
    }
}
