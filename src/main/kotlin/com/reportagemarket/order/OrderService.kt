package com.reportagemarket.order

import com.reportagemarket.common.BadRequestException
import com.reportagemarket.common.NotFoundException
import com.reportagemarket.reportage.ReportageRepository
import com.reportagemarket.reportage.ReportageStatus
import com.reportagemarket.user.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val purchaseRepository: PurchaseRepository,
    private val reportageRepository: ReportageRepository,
) {

    fun listForBuyer(buyerId: UUID, pageable: Pageable): Page<Order> =
        orderRepository.findAllByBuyerId(buyerId, pageable)

    fun getOwned(orderId: UUID, buyer: User): Order {
        val order = orderRepository.findById(orderId)
            .orElseThrow { NotFoundException("Order $orderId not found") }
        if (order.buyer.id != buyer.id) {
            throw NotFoundException("Order $orderId not found")
        }
        return order
    }

    @Transactional
    fun createOrder(buyer: User, req: CreateOrderRequest): Order {
        if (req.reportageIds.isEmpty()) throw BadRequestException("Order must include at least one reportage")

        val reportages = reportageRepository.findAllById(req.reportageIds).toList()
        if (reportages.size != req.reportageIds.size) {
            throw BadRequestException("One or more reportages do not exist")
        }
        reportages.forEach {
            if (it.status != ReportageStatus.PUBLISHED) {
                throw BadRequestException("Reportage '${it.slug}' is not available for purchase")
            }
        }
        val currencies = reportages.map { it.currency }.toSet()
        if (currencies.size > 1) {
            throw BadRequestException("All reportages in an order must share one currency, got=$currencies")
        }
        // Skip already-purchased ones to avoid double-buying
        val buyerId = requireNotNull(buyer.id)
        val toBuy = reportages.filterNot {
            purchaseRepository.existsByBuyerIdAndReportageId(buyerId, requireNotNull(it.id))
        }
        if (toBuy.isEmpty()) {
            throw BadRequestException("All requested reportages are already purchased")
        }

        val currency = currencies.first()
        val order = Order(
            buyer = buyer,
            status = OrderStatus.PENDING,
            currency = currency,
        )
        toBuy.forEach { r ->
            order.items.add(
                OrderItem(
                    order = order,
                    reportage = r,
                    unitPrice = r.price,
                    currency = r.currency,
                )
            )
        }
        order.totalAmount = order.items.fold(BigDecimal.ZERO) { acc, it -> acc + it.unitPrice }
        return orderRepository.save(order)
    }

    /**
     * Stand-in for a real payment gateway callback. In production, this would be
     * triggered by the payment provider webhook after a successful charge.
     */
    @Transactional
    fun markPaid(orderId: UUID, buyer: User): Order {
        val order = getOwned(orderId, buyer)
        if (order.status != OrderStatus.PENDING) {
            throw BadRequestException("Only PENDING orders can be paid, current=${order.status}")
        }
        order.status = OrderStatus.PAID
        order.paidAt = Instant.now()

        order.items.forEach { item ->
            val buyerId = requireNotNull(buyer.id)
            val reportageId = requireNotNull(item.reportage.id)
            val alreadyOwned = purchaseRepository.existsByBuyerIdAndReportageId(buyerId, reportageId)
            if (!alreadyOwned) {
                purchaseRepository.save(
                    Purchase(
                        buyer = buyer,
                        reportage = item.reportage,
                        order = order,
                    )
                )
            }
        }
        return order
    }

    @Transactional
    fun cancel(orderId: UUID, buyer: User): Order {
        val order = getOwned(orderId, buyer)
        if (order.status != OrderStatus.PENDING) {
            throw BadRequestException("Only PENDING orders can be cancelled, current=${order.status}")
        }
        order.status = OrderStatus.CANCELLED
        return order
    }
}
