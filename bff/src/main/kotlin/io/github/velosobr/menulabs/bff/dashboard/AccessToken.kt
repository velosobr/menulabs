package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.problemOf
import org.springframework.context.annotation.Configuration
import org.springframework.core.MethodParameter
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

private val bearerToken = Regex("""Bearer [\w.~+/-]+=*""", RegexOption.IGNORE_CASE)

/** The access token of the request, still unchecked. Only the backend knows whether it is valid. */
class AccessToken(val authorization: String)

@Configuration(proxyBeanMethods = false)
class AccessTokenConfig : WebMvcConfigurer {

    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        resolvers += AccessTokenResolver()
    }
}

private class AccessTokenResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean = parameter.parameterType == AccessToken::class.java

    override fun resolveArgument(
        parameter: MethodParameter,
        container: ModelAndViewContainer?,
        request: NativeWebRequest,
        binderFactory: WebDataBinderFactory?,
    ): AccessToken {
        val authorization = request.getHeader(HttpHeaders.AUTHORIZATION)
        if (authorization == null || !bearerToken.matches(authorization)) throw ProblemException(problemOf(HttpStatus.UNAUTHORIZED))
        return AccessToken(authorization)
    }
}
