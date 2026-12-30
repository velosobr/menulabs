package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.error.BackendFailureHandler
import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.ProblemExceptionHandler
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.errorScreen
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.client.RestClientException
import org.springframework.web.method.HandlerMethod

@ControllerAdvice(basePackageClasses = [PageErrorHandler::class])
@Order(Ordered.HIGHEST_PRECEDENCE)
class PageErrorHandler(
    private val pageRenderer: PageRenderer,
    private val texts: StorefrontTexts,
    private val backendFailureHandler: BackendFailureHandler,
    private val problemExceptionHandler: ProblemExceptionHandler,
) {

    @ExceptionHandler(ProblemException::class)
    fun handleProblem(ex: ProblemException): ResponseEntity<String> = pageOf(HttpStatus.valueOf(ex.problem.status))

    @ExceptionHandler(RestClientException::class)
    fun handleBackendFailure(ex: RestClientException, handler: HandlerMethod): ResponseEntity<String> =
        pageOf(backendFailureHandler.handleBackendFailure(ex, handler).statusCode)

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ResponseEntity<String> = pageOf(problemExceptionHandler.handleUnexpected(ex).statusCode)

    private fun pageOf(status: HttpStatusCode): ResponseEntity<String> =
        if (status == HttpStatus.NOT_FOUND) {
            pageRenderer.render(status, texts.storeNotFound.title) { context ->
                errorScreen(Icon.STORE, texts.storeNotFound, context)
            }
        } else {
            pageRenderer.render(status, texts.pageFailed.title) { context ->
                errorScreen(Icon.CLOUD_OFF, texts.pageFailed, context, canTryAgain = true)
            }
        }
}
