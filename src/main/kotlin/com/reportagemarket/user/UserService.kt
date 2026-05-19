package com.reportagemarket.user

import com.reportagemarket.common.ConflictException
import com.reportagemarket.common.NotFoundException
import com.reportagemarket.security.JwtService
import com.reportagemarket.vendor.VendorService
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService,
    private val vendorService: VendorService,
    @Value("\${app.security.jwt.expiration-ms}") private val expirationMs: Long,
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw ConflictException("Email already registered")
        }
        val user = User(
            email = request.email,
            passwordHash = passwordEncoder.encode(request.password),
            displayName = request.displayName,
            role = request.role,
        )
        val saved = userRepository.save(user)

        // Auto-provision an empty vendor profile if registering as a vendor
        if (saved.role == Role.VENDOR) {
            vendorService.ensureProfileFor(saved)
        }

        return issueToken(saved)
    }

    fun login(request: LoginRequest): AuthResponse {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email, request.password)
        )
        val user = userRepository.findByEmail(request.email)
            ?: throw NotFoundException("User not found")
        return issueToken(user)
    }

    fun getByEmail(email: String): User =
        userRepository.findByEmail(email) ?: throw NotFoundException("User not found")

    private fun issueToken(user: User): AuthResponse {
        val token = jwtService.generateToken(
            subject = user.email,
            claims = mapOf("role" to user.role.name, "uid" to user.id.toString()),
        )
        return AuthResponse(
            token = token,
            expiresInMs = expirationMs,
            user = UserResponse.from(user),
        )
    }
}
