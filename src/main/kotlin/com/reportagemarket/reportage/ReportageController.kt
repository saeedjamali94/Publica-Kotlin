package com.reportagemarket.reportage

import com.reportagemarket.common.PageResponse
import com.reportagemarket.order.PurchaseService
import com.reportagemarket.user.UserService
import com.reportagemarket.vendor.VendorService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirements
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/reportages")
@Tag(name = "Reportages", description = "Vendor-published reportages (articles/reports)")
class ReportageController(
    private val reportageService: ReportageService,
    private val vendorService: VendorService,
    private val userService: UserService,
    private val purchaseService: PurchaseService,
) {

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "List published reportages (public)")
    fun listPublished(pageable: Pageable): PageResponse<ReportageResponse> =
        PageResponse.from(reportageService.listPublished(pageable), ReportageResponse::from)

    @GetMapping("/{slug}")
    @SecurityRequirements
    @Operation(
        summary = "Get a reportage by slug",
        description = "Anyone can see metadata + summary. " +
            "The body/contentUrl is included only if the caller has purchased it.",
    )
    fun getBySlug(
        @PathVariable slug: String,
        @AuthenticationPrincipal principal: UserDetails?,
    ): ReportageDetailResponse {
        val reportage = reportageService.getBySlug(slug)
        val includeBody = principal != null && purchaseService.userHasPurchased(
            email = principal.username,
            reportageId = requireNotNull(reportage.id),
        )
        return ReportageDetailResponse.from(reportage, includeBody)
    }

    @PostMapping
    @PreAuthorize("hasRole('VENDOR')")
    @Operation(summary = "Vendor creates a new reportage as DRAFT")
    fun create(
        @AuthenticationPrincipal principal: UserDetails,
        @RequestBody @Valid request: CreateReportageRequest,
    ): ResponseEntity<ReportageResponse> {
        val vendor = currentVendor(principal)
        val created = reportageService.create(vendor, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ReportageResponse.from(created))
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('VENDOR')")
    @Operation(summary = "Vendor updates one of their own reportages")
    fun update(
        @AuthenticationPrincipal principal: UserDetails,
        @PathVariable id: UUID,
        @RequestBody @Valid request: UpdateReportageRequest,
    ): ReportageResponse {
        val vendor = currentVendor(principal)
        return ReportageResponse.from(reportageService.update(id, vendor, request))
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('VENDOR')")
    @Operation(summary = "Submit a DRAFT reportage for admin review")
    fun submit(
        @AuthenticationPrincipal principal: UserDetails,
        @PathVariable id: UUID,
    ): ReportageResponse {
        val vendor = currentVendor(principal)
        return ReportageResponse.from(reportageService.submitForReview(id, vendor))
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin publishes a PENDING_REVIEW reportage")
    fun publish(@PathVariable id: UUID): ReportageResponse =
        ReportageResponse.from(reportageService.publish(id))

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    @Operation(summary = "Archive a reportage (own as vendor, any as admin)")
    fun archive(
        @AuthenticationPrincipal principal: UserDetails,
        @PathVariable id: UUID,
    ): ReportageResponse {
        val user = userService.getByEmail(principal.username)
        val vendor = if (user.role.name == "VENDOR") currentVendor(principal) else null
        return ReportageResponse.from(reportageService.archive(id, vendor))
    }

    private fun currentVendor(principal: UserDetails) =
        vendorService.getByUserId(requireNotNull(userService.getByEmail(principal.username).id))
}
