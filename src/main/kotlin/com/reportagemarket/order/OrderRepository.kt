package com.reportagemarket.order

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OrderRepository : JpaRepository<Order, UUID> {
    fun findAllByBuyerId(buyerId: UUID, pageable: Pageable): Page<Order>
}

interface PurchaseRepository : JpaRepository<Purchase, UUID> {
    fun existsByBuyerIdAndReportageId(buyerId: UUID, reportageId: UUID): Boolean
    fun findAllByBuyerId(buyerId: UUID, pageable: Pageable): Page<Purchase>
}
