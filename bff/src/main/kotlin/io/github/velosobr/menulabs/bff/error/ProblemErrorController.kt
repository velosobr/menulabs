package io.github.velosobr.menulabs.bff.error

import jakarta.servlet.RequestDispatcher
import jakarta.servlet.http.HttpServletRequest
import org.springframework.boot.webmvc.error.ErrorController
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ProblemErrorController : ErrorController {

    @RequestMapping("\${spring.web.error.path:/error}")
    fun error(request: HttpServletRequest): ResponseEntity<Any> {
        val status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) as? Int
        return problemOf(HttpStatusCode.valueOf(status ?: HttpStatus.NOT_FOUND.value())).toResponse()
    }
}
