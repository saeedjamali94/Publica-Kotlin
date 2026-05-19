package com.reportagemarket.order

import com.reportagemarket.user.UserRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PurchaseService(
    private val purchaseRepository: PurchaseRepository,
    private val userRepository: UserRepository,
) {

    fun userHasPurchased(email: String, reportageId: UUID): Boolean {
        val user = userRepository.findByEmail(email) ?: return false
        val userId = user.id ?: return false
        return purchaseRepository.existsByBuyerIdAndReportageId(userId, reportageId)
    }

    fun listForBuyer(buyerId: UUID, pageable: Pageable): Page<Purchase> =
        purchaseRepository.findAllByBuyerId(buyerId, pageable)
}
