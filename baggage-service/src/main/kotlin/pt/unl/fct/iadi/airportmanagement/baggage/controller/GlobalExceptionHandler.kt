package pt.unl.fct.iadi.airportmanagement.baggage.controller
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.DuplicateBaggageClaimException
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.DuplicateTagNumberException
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.ErrorResponse

@ControllerAdvice
class GlobalExceptionHandler {
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val detailedMessage = ex.bindingResult.fieldErrors
            .joinToString("; ") { "${it.field}: ${it.defaultMessage}" }

        logger.warn("Validation error: {}", detailedMessage)

        return ResponseEntity
            .badRequest()
            .body(ErrorResponse("VALIDATION", "The request contains invalid data."))
    }

    @ExceptionHandler(IllegalStateException::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ErrorResponse> {
        logger.error("Illegal application state", ex)

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred."))
    }

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        logger.warn("Bad request: {}", ex.message, ex)

        return ResponseEntity
            .badRequest()
            .body(ErrorResponse("BAD_REQUEST", "The request could not be processed."))
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNoSuchElement(ex: NoSuchElementException): ResponseEntity<ErrorResponse> {
        logger.warn("Resource not found: {}", ex.message)

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse("NOT_FOUND", "The requested resource was not found."))
    }

    @ExceptionHandler(IllegalAccessException::class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    fun handleIllegalAccess(ex: IllegalAccessException): ResponseEntity<ErrorResponse> {
        logger.warn("Access denied: {}", ex.message)

        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ErrorResponse("FORBIDDEN", "You do not have permission to perform this action."))
    }

    @ExceptionHandler(DuplicateBaggageClaimException::class, DuplicateTagNumberException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun handleConflict(ex: RuntimeException): ResponseEntity<ErrorResponse> {
        logger.warn("Conflict: {}", ex.message)

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse("CONFLICT", ex.message))
    }
}