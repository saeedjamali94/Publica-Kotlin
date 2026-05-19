package com.reportagemarket.user

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirements
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, login, current user")
class AuthController(
    private val userService: UserService,
) {

    @PostMapping("/register")
    @SecurityRequirements
    @Operation(summary = "Register a new buyer or vendor account")
    fun register(@RequestBody @Valid request: RegisterRequest): ResponseEntity<AuthResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request))

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Log in and receive a JWT")
    fun login(@RequestBody @Valid request: LoginRequest): AuthResponse =
        userService.login(request)

    @GetMapping("/me")
    @Operation(summary = "Returns the currently authenticated user")
    fun me(@AuthenticationPrincipal principal: UserDetails): UserResponse =
        UserResponse.from(userService.getByEmail(principal.username))
}
