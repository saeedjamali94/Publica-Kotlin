package com.reportagemarket.reportage

import com.reportagemarket.common.BadRequestException
import com.reportagemarket.common.ForbiddenException
import com.reportagemarket.common.NotFoundException
import com.reportagemarket.vendor.Vendor
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.text.Normalizer
import java.time.Instant
import java.util.Locale
import java.util.UUID

@Service
class ReportageService(
    private val reportageRepository: ReportageRepository,
    private val categoryRepository: CategoryRepository,
) {

    fun listPublished(pageable: Pageable): Page<Reportage> =
        reportageRepository.findAllByStatus(ReportageStatus.PUBLISHED, pageable)

    fun listForVendor(vendorId: UUID, pageable: Pageable): Page<Reportage> =
        reportageRepository.findAllByVendorId(vendorId, pageable)

    fun getById(id: UUID): Reportage =
        reportageRepository.findById(id).orElseThrow { NotFoundException("Reportage $id not found") }

    fun getBySlug(slug: String): Reportage =
        reportageRepository.findBySlug(slug) ?: throw NotFoundException("Reportage '$slug' not found")

    @Transactional
    fun create(vendor: Vendor, req: CreateReportageRequest): Reportage {
        val slug = uniqueSlug(slugify(req.title))
        val reportage = Reportage(
            vendor = vendor,
            title = req.title,
            slug = slug,
            summary = req.summary,
            body = req.body,
            contentUrl = req.contentUrl,
            price = req.price,
            currency = req.currency.uppercase(Locale.ROOT),
            status = ReportageStatus.DRAFT,
            categories = resolveCategories(req.categorySlugs),
        )
        return reportageRepository.save(reportage)
    }

    @Transactional
    fun update(id: UUID, vendor: Vendor, req: UpdateReportageRequest): Reportage {
        val reportage = getById(id)
        requireOwner(reportage, vendor)
        req.title?.let { reportage.title = it }
        req.summary?.let { reportage.summary = it }
        req.body?.let { reportage.body = it }
        req.contentUrl?.let { reportage.contentUrl = it }
        req.price?.let { reportage.price = it }
        req.currency?.let { reportage.currency = it.uppercase(Locale.ROOT) }
        req.categorySlugs?.let { reportage.categories = resolveCategories(it) }
        reportage.updatedAt = Instant.now()
        return reportage
    }

    @Transactional
    fun submitForReview(id: UUID, vendor: Vendor): Reportage {
        val reportage = getById(id)
        requireOwner(reportage, vendor)
        if (reportage.status != ReportageStatus.DRAFT) {
            throw BadRequestException("Only DRAFT reportages can be submitted, current=${reportage.status}")
        }
        reportage.status = ReportageStatus.PENDING_REVIEW
        reportage.updatedAt = Instant.now()
        return reportage
    }

    @Transactional
    fun publish(id: UUID): Reportage {
        val reportage = getById(id)
        if (reportage.status != ReportageStatus.PENDING_REVIEW) {
            throw BadRequestException("Only PENDING_REVIEW reportages can be published, current=${reportage.status}")
        }
        reportage.status = ReportageStatus.PUBLISHED
        reportage.publishedAt = Instant.now()
        reportage.updatedAt = Instant.now()
        return reportage
    }

    @Transactional
    fun archive(id: UUID, vendor: Vendor?): Reportage {
        val reportage = getById(id)
        // Vendors can only archive their own. Admin (vendor = null) can archive anything.
        if (vendor != null) requireOwner(reportage, vendor)
        reportage.status = ReportageStatus.ARCHIVED
        reportage.updatedAt = Instant.now()
        return reportage
    }

    private fun requireOwner(reportage: Reportage, vendor: Vendor) {
        if (reportage.vendor.id != vendor.id) {
            throw ForbiddenException("You do not own this reportage")
        }
    }

    private fun resolveCategories(slugs: Set<String>): MutableSet<Category> {
        if (slugs.isEmpty()) return mutableSetOf()
        return slugs.map { slug ->
            categoryRepository.findBySlug(slug)
                ?: throw BadRequestException("Unknown category slug '$slug'")
        }.toMutableSet()
    }

    private fun uniqueSlug(base: String): String {
        if (!reportageRepository.existsBySlug(base)) return base
        var i = 2
        while (reportageRepository.existsBySlug("$base-$i")) i++
        return "$base-$i"
    }

    private fun slugify(value: String): String {
        val normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        return normalized
            .lowercase(Locale.ROOT)
            .replace("[^a-z0-9]+".toRegex(), "-")
            .trim('-')
            .ifBlank { "reportage" }
    }
}
