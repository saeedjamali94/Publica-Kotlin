package com.reportagemarket.reportage

import com.reportagemarket.vendor.Vendor
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "reportages")
class Reportage(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false)
    var vendor: Vendor,

    @Column(nullable = false)
    var title: String,

    @Column(nullable = false, unique = true)
    var slug: String,

    @Column(nullable = false, columnDefinition = "text")
    var summary: String,

    /** Markdown body. For longer pieces, store a URL/object key instead. */
    @Column(columnDefinition = "text")
    var body: String? = null,

    /** Optional pointer to externally stored content (S3, etc.). */
    @Column(name = "content_url")
    var contentUrl: String? = null,

    @Column(nullable = false, precision = 12, scale = 2)
    var price: BigDecimal,

    @Column(nullable = false, length = 3)
    var currency: String = "USD",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ReportageStatus = ReportageStatus.DRAFT,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "reportage_categories",
        joinColumns = [JoinColumn(name = "reportage_id")],
        inverseJoinColumns = [JoinColumn(name = "category_id")],
    )
    var categories: MutableSet<Category> = mutableSetOf(),

    @Column(name = "published_at")
    var publishedAt: Instant? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
