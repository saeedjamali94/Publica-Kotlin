package com.reportagemarket.reportage

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class CreateReportageRequest(
    @field:NotBlank @field:Size(max = 200) val title: String,
    @field:NotBlank @field:Size(max = 1000) val summary: String,
    val body: String? = null,
    val contentUrl: String? = null,
    @field:DecimalMin("0.0") val price: BigDecimal,
    @field:Size(min = 3, max = 3) val currency: String = "USD",
    val categorySlugs: Set<String> = emptySet(),
)

data class UpdateReportageRequest(
    @field:Size(max = 200) val title: String?,
    @field:Size(max = 1000) val summary: String?,
    val body: String? = null,
    val contentUrl: String? = null,
    @field:DecimalMin("0.0") val price: BigDecimal? = null,
    @field:Size(min = 3, max = 3) val currency: String? = null,
    val categorySlugs: Set<String>? = null,
)

data class ReportageResponse(
    val id: UUID,
    val title: String,
    val slug: String,
    val summary: String,
    val price: BigDecimal,
    val currency: String,
    val status: ReportageStatus,
    val vendorId: UUID,
    val vendorSlug: String,
    val categories: List<String>,
    val publishedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(r: Reportage) = ReportageResponse(
            id = requireNotNull(r.id),
            title = r.title,
            slug = r.slug,
            summary = r.summary,
            price = r.price,
            currency = r.currency,
            status = r.status,
            vendorId = requireNotNull(r.vendor.id),
            vendorSlug = r.vendor.storeSlug,
            categories = r.categories.map { it.slug }.sorted(),
            publishedAt = r.publishedAt,
            createdAt = r.createdAt,
            updatedAt = r.updatedAt,
        )
    }
}

data class ReportageDetailResponse(
    val id: UUID,
    val title: String,
    val slug: String,
    val summary: String,
    val body: String?,
    val contentUrl: String?,
    val price: BigDecimal,
    val currency: String,
    val status: ReportageStatus,
    val vendorId: UUID,
    val vendorSlug: String,
    val categories: List<String>,
    val publishedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(r: Reportage, includeBody: Boolean) = ReportageDetailResponse(
            id = requireNotNull(r.id),
            title = r.title,
            slug = r.slug,
            summary = r.summary,
            body = if (includeBody) r.body else null,
            contentUrl = if (includeBody) r.contentUrl else null,
            price = r.price,
            currency = r.currency,
            status = r.status,
            vendorId = requireNotNull(r.vendor.id),
            vendorSlug = r.vendor.storeSlug,
            categories = r.categories.map { it.slug }.sorted(),
            publishedAt = r.publishedAt,
            createdAt = r.createdAt,
            updatedAt = r.updatedAt,
        )
    }
}
