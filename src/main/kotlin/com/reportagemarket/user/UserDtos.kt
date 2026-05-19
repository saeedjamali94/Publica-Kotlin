package com.reportagemarket.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class RegisterRequest(
    @field:Email val email: String,
    @field:NotBlank @field:Size(min = 8, max = 100) val password: String,
    @field:NotBlank @field:Size(max = 100) val displayName: String,
    val role: Role = Role.BUYER,
)

data class LoginRequest(
    @field:Email val email: String,
    @field:NotBlank val password: String,
)

data class AuthResponse(
    val token: String,
    val tokenType: String = "Bearer",
    val expiresInMs: Long,
    val user: UserResponse,
)

data class UserResponse(
    val id: UUID,
    val email: String,
    val displayName: String,
    val role: Role,
    val createdAt: Instant,
) {
    companion object {
        fun from(user: User) = UserResponse(
            id = requireNotNull(user.id),
            email = user.email,
            displayName = user.displayName,
            role = user.role,
            createdAt = user.createdAt,
        )
    }
}
