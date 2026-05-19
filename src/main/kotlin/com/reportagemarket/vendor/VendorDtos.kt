package com.reportagemarket.vendor

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class VendorResponse(
    val id: UUID,
    val storeName: String,
    val storeSlug: String,
    val bio: String?,
    val verified: Boolean,
    val createdAt: Instant,
) {
    companion object {
        fun from(v: Vendor) = VendorResponse(
            id = requireNotNull(v.id),
            storeName = v.storeName,
            storeSlug = v.storeSlug,
            bio = v.bio,
            verified = v.verified,
            createdAt = v.createdAt,
        )
    }
}

data class UpdateVendorRequest(
    @field:NotBlank @field:Size(max = 120) val storeName: String,
    @field:Size(max = 2000) val bio: String? = null,
    @field:Size(max = 120) val payoutAccount: String? = null,
)
