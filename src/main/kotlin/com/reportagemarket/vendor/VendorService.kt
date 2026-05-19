package com.reportagemarket.vendor

import com.reportagemarket.common.NotFoundException
import com.reportagemarket.user.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.text.Normalizer
import java.util.Locale
import java.util.UUID

@Service
class VendorService(
    private val vendorRepository: VendorRepository,
) {

    fun list(pageable: Pageable): Page<Vendor> = vendorRepository.findAll(pageable)

    fun getBySlug(slug: String): Vendor =
        vendorRepository.findByStoreSlug(slug) ?: throw NotFoundException("Vendor '$slug' not found")

    fun getById(id: UUID): Vendor =
        vendorRepository.findById(id).orElseThrow { NotFoundException("Vendor $id not found") }

    fun getByUserId(userId: UUID): Vendor =
        vendorRepository.findByUserId(userId)
            ?: throw NotFoundException("Vendor profile for user $userId not found")

    @Transactional
    fun ensureProfileFor(user: User): Vendor {
        val existing = vendorRepository.findByUserId(requireNotNull(user.id))
        if (existing != null) return existing
        val baseSlug = slugify(user.displayName.ifBlank { user.email.substringBefore('@') })
        val storeSlug = uniqueSlug(baseSlug)
        val vendor = Vendor(
            user = user,
            storeName = user.displayName,
            storeSlug = storeSlug,
        )
        return vendorRepository.save(vendor)
    }

    @Transactional
    fun updateOwn(userId: UUID, req: UpdateVendorRequest): Vendor {
        val vendor = getByUserId(userId)
        vendor.storeName = req.storeName
        vendor.bio = req.bio
        vendor.payoutAccount = req.payoutAccount
        return vendor
    }

    private fun uniqueSlug(base: String): String {
        if (!vendorRepository.existsByStoreSlug(base)) return base
        var i = 2
        while (vendorRepository.existsByStoreSlug("$base-$i")) i++
        return "$base-$i"
    }

    private fun slugify(value: String): String {
        val normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        return normalized
            .lowercase(Locale.ROOT)
            .replace("[^a-z0-9]+".toRegex(), "-")
            .trim('-')
            .ifBlank { "vendor" }
    }
}
