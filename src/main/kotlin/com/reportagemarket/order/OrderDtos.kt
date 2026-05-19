package com.reportagemarket.order

import jakarta.validation.constraints.NotEmpty
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class CreateOrderRequest(
    @field:NotEmpty val reportageIds: Set<UUID>,
)

data class OrderItemResponse(
    val reportageId: UUID,
    val reportageSlug: String,
    val title: String,
    val unitPrice: BigDecimal,
    val currency: String,
) {
    companion object {
        fun from(item: OrderItem) = OrderItemResponse(
            reportageId = requireNotNull(item.reportage.id),
            reportageSlug = item.reportage.slug,
            title = item.reportage.title,
            unitPrice = item.unitPrice,
            currency = item.currency,
        )
    }
}

data class OrderResponse(
    val id: UUID,
    val status: OrderStatus,
    val totalAmount: BigDecimal,
    val currency: String,
    val items: List<OrderItemResponse>,
    val createdAt: Instant,
    val paidAt: Instant?,
) {
    companion object {
        fun from(order: Order) = OrderResponse(
            id = requireNotNull(order.id),
            status = order.status,
            totalAmount = order.totalAmount,
            currency = order.currency,
            items = order.items.map(OrderItemResponse::from),
            createdAt = order.createdAt,
            paidAt = order.paidAt,
        )
    }
}

data class PurchaseResponse(
    val id: UUID,
    val reportageId: UUID,
    val reportageSlug: String,
    val title: String,
    val grantedAt: Instant,
) {
    companion object {
        fun from(p: Purchase) = PurchaseResponse(
            id = requireNotNull(p.id),
            reportageId = requireNotNull(p.reportage.id),
            reportageSlug = p.reportage.slug,
            title = p.reportage.title,
            grantedAt = p.grantedAt,
        )
    }
}
