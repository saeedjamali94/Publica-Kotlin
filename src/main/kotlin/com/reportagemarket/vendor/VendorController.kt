package com.reportagemarket.vendor

import com.reportagemarket.common.PageResponse
import com.reportagemarket.user.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/vendors")
@Tag(name = "Vendors", description = "Vendor store profiles")
class VendorController(
    private val vendorService: VendorService,
    private val userService: UserService,
) {

    @GetMapping
    @Operation(summary = "List all vendors (public)")
    fun list(pageable: Pageable): PageResponse<VendorResponse> =
        PageResponse.from(vendorService.list(pageable), VendorResponse::from)

    @GetMapping("/{slug}")
    @Operation(summary = "Get a vendor by slug (public)")
    fun getBySlug(@PathVariable slug: String): VendorResponse =
        VendorResponse.from(vendorService.getBySlug(slug))

    @PutMapping("/me")
    @PreAuthorize("hasRole('VENDOR')")
    @Operation(summary = "Update the authenticated vendor's own profile")
    fun updateOwn(
        @AuthenticationPrincipal principal: UserDetails,
        @RequestBody @Valid request: UpdateVendorRequest,
    ): VendorResponse {
        val user = userService.getByEmail(principal.username)
        val updated = vendorService.updateOwn(requireNotNull(user.id), request)
        return VendorResponse.from(updated)
    }
}
