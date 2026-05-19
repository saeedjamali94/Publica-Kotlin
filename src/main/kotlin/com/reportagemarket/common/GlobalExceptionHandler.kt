package com.reportagemarket.common

import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(ex: NotFoundException, req: HttpServletRequest) =
        build(HttpStatus.NOT_FOUND, ex.message ?: "Not found", req)

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException, req: HttpServletRequest) =
        build(HttpStatus.BAD_REQUEST, ex.message ?: "Bad request", req)

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException, req: HttpServletRequest) =
        build(HttpStatus.CONFLICT, ex.message ?: "Conflict", req)

    @ExceptionHandler(ForbiddenException::class, AccessDeniedException::class)
    fun handleForbidden(ex: Exception, req: HttpServletRequest) =
        build(HttpStatus.FORBIDDEN, ex.message ?: "Forbidden", req)

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentials(ex: BadCredentialsException, req: HttpServletRequest) =
        build(HttpStatus.UNAUTHORIZED, "Invalid email or password", req)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException, req: HttpServletRequest): ResponseEntity<ApiError> {
        val details = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "invalid") }
        val body = ApiError(
            status = HttpStatus.BAD_REQUEST.value(),
            error = HttpStatus.BAD_REQUEST.reasonPhrase,
            message = "Validation failed",
            path = req.requestURI,
            details = details,
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body)
    }

    @ExceptionHandler(Exception::class)
    fun handleAny(ex: Exception, req: HttpServletRequest) =
        build(HttpStatus.INTERNAL_SERVER_ERROR, ex.message ?: "Internal error", req)

    private fun build(status: HttpStatus, message: String, req: HttpServletRequest): ResponseEntity<ApiError> {
        val body = ApiError(
            status = status.value(),
            error = status.reasonPhrase,
            message = message,
            path = req.requestURI,
        )
        return ResponseEntity.status(status).body(body)
    }
}
