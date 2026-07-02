package pt.unl.fct.iadi.airportmanagement.frontend.controller

import feign.FeignException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.servlet.ModelAndView

@ControllerAdvice
class GlobalExceptionHandler {

    companion object {
        private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    }

    @ExceptionHandler(FeignException::class)
    fun handleFeignException(e: FeignException): ModelAndView {
        val responseBody = runCatching { e.contentUTF8() }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }

        logger.error(
            "FeignException occurred. Status: ${e.status()}, Response body: $responseBody",
            e
        )

        val status = HttpStatus.resolve(e.status()) ?: HttpStatus.INTERNAL_SERVER_ERROR

        val message = when (status) {
            HttpStatus.FORBIDDEN ->
                "You do not have permission to perform this action."

            HttpStatus.NOT_FOUND ->
                "The requested resource could not be found."

            HttpStatus.BAD_REQUEST ->
                "The request could not be processed. Please check the information provided."

            HttpStatus.CONFLICT ->
                "The request could not be completed because of a conflict with the current data."

            HttpStatus.UNAUTHORIZED ->
                "You need to be logged in to access this page."

            HttpStatus.INTERNAL_SERVER_ERROR ->
                "A server error occurred. Please try again later."

            else ->
                "Something went wrong while processing your request. Please try again later."
        }

        return errorView(status, message)
    }

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDeniedException(e: AccessDeniedException): ModelAndView {
        logger.error("AccessDeniedException occurred.", e)

        return errorView(
            HttpStatus.FORBIDDEN,
            "You do not have permission to access this page."
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(e: Exception): ModelAndView {
        logger.error("Unexpected exception occurred.", e)

        return errorView(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "A server error occurred. Please try again later."
        )
    }

    private fun errorView(status: HttpStatus, message: String): ModelAndView {
        return ModelAndView("error").apply {
            setStatus(status)
            addObject("message", message)
        }
    }
}