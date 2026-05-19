package com.reportagemarket.order

import com.reportagemarket.reportage.Reportage
import com.reportagemarket.user.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import java.util.UUID

/**
 * Grants a buyer permanent read access to a reportage.
 * One row per (buyer, reportage). Created when the parent order is PAID.
 */
@Entity
@Table(
    name = "purchases",
    uniqueConstraints = [UniqueConstraint(columnNames = ["buyer_id", "reportage_id"])],
)
class Purchase(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    var buyer: User,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reportage_id", nullable = false)
    var reportage: Reportage,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    var order: Order,

    @Column(name = "granted_at", nullable = false, updatable = false)
    val grantedAt: Instant = Instant.now(),
)
