package com.reportagemarket.vendor

import com.reportagemarket.user.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "vendors")
class Vendor(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    var user: User,

    @Column(name = "store_name", nullable = false)
    var storeName: String,

    @Column(name = "store_slug", nullable = false, unique = true)
    var storeSlug: String,

    @Column(columnDefinition = "text")
    var bio: String? = null,

    @Column(name = "verified", nullable = false)
    var verified: Boolean = false,

    @Column(name = "payout_account")
    var payoutAccount: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
