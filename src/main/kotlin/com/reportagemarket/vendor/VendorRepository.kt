package com.reportagemarket.vendor

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface VendorRepository : JpaRepository<Vendor, UUID> {
    fun findByStoreSlug(storeSlug: String): Vendor?
    fun findByUserId(userId: UUID): Vendor?
    fun existsByStoreSlug(storeSlug: String): Boolean
}
