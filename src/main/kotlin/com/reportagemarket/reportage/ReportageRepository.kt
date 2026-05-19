package com.reportagemarket.reportage

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ReportageRepository : JpaRepository<Reportage, UUID> {
    fun findBySlug(slug: String): Reportage?
    fun existsBySlug(slug: String): Boolean
    fun findAllByStatus(status: ReportageStatus, pageable: Pageable): Page<Reportage>
    fun findAllByVendorId(vendorId: UUID, pageable: Pageable): Page<Reportage>
}

interface CategoryRepository : JpaRepository<Category, UUID> {
    fun findBySlug(slug: String): Category?
}
