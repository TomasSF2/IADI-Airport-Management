package pt.unl.fct.iadi.airportmanagement.baggage.controller

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.mockito.kotlin.mock
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.DuplicateBaggageClaimException
import java.util.*
import kotlin.test.assertEquals

class TestGlobalExceptionHandler {

    private val handler = GlobalExceptionHandler()

    @Test
    fun `handleIllegalArgument should return 400`() {
        val ex = IllegalArgumentException("Bad request")
        val response = handler.handleIllegalArgument(ex)

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertEquals("BAD_REQUEST", response.body?.error)
    }

    @Test
    fun `handleNoSuchElement should return 404`() {
        val ex = NoSuchElementException("Not found")
        val response = handler.handleNoSuchElement(ex)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertEquals("NOT_FOUND", response.body?.error)
    }

    @Test
    fun `handleIllegalAccess should return 403`() {
        val ex = IllegalAccessException("Denied")
        val response = handler.handleIllegalAccess(ex)

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
        assertEquals("FORBIDDEN", response.body?.error)
    }

    @Test
    fun `handleConflict should return 409`() {
        val ex = DuplicateBaggageClaimException()
        val response = handler.handleConflict(ex)
        assertEquals(HttpStatus.CONFLICT, response.statusCode)
        assertEquals("CONFLICT", response.body?.error)
    }

    @Test
    fun `handleIllegalState should return 500`() {
        val ex = IllegalStateException("Error")
        val response = handler.handleIllegalState(ex)
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.statusCode)
        assertEquals("INTERNAL_SERVER_ERROR", response.body?.error)
    }

    @Test
    fun `handleValidation should return 400`() {
        val bindingResult = org.springframework.validation.BeanPropertyBindingResult(null, "request")
        val ex = org.springframework.web.bind.MethodArgumentNotValidException(mock<org.springframework.core.MethodParameter>(), bindingResult)
        val response = handler.handleValidation(ex)
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertEquals("VALIDATION", response.body?.error)
    }
}

