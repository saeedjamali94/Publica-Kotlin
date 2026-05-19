package com.reportagemarket.order

import com.reportagemarket.common.PageResponse
import com.reportagemarket.user.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Buyer orders and purchases")
class OrderController(
    private val orderService: OrderService,
    private val purchaseService: PurchaseService,
    private val userService: UserService,
) {

    @PostMapping
    @PreAuthorize("hasAnyRole('BUYER','VENDOR','ADMIN')")
    @Operation(summary = "Create a new pending order for a set of reportages")
    fun create(
        @AuthenticationPrincipal principal: UserDetails,
        @RequestBody @Valid request: CreateOrderRequest,
    ): ResponseEntity<OrderResponse> {
        val buyer = userService.getByEmail(principal.username)
        val order = orderService.createOrder(buyer, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(order))
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List the authenticated buyer's orders")
    fun list(
        @AuthenticationPrincipal principal: UserDetails,
        pageable: Pageable,
    ): PageResponse<OrderResponse> {
        val buyer = userService.getByEmail(principal.username)
        return PageResponse.from(
            orderService.listForBuyer(requireNotNull(buyer.id), pageable),
            OrderResponse::from,
        )
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a specific order owned by the caller")
    fun get(
        @AuthenticationPrincipal principal: UserDetails,
        @PathVariable id: UUID,
    ): OrderResponse {
        val buyer = userService.getByEmail(principal.username)
        return OrderResponse.from(orderService.getOwned(id, buyer))
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Mark an order as PAID (placeholder for payment provider webhook)",
        description = "In production, this endpoint is replaced by a verified webhook " +
            "from the payment gateway. Kept simple here for scaffolding purposes.",
    )
    fun pay(
        @AuthenticationPrincipal principal: UserDetails,
        @PathVariable id: UUID,
    ): OrderResponse {
        val buyer = userService.getByEmail(principal.username)
        return OrderResponse.from(orderService.markPaid(id, buyer))
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cancel a PENDING order")
    fun cancel(
        @AuthenticationPrincipal principal: UserDetails,
        @PathVariable id: UUID,
    ): OrderResponse {
        val buyer = userService.getByEmail(principal.username)
        return OrderResponse.from(orderService.cancel(id, buyer))
    }

    @GetMapping("/me/purchases")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all reportages the caller has purchased")
    fun listOwnPurchases(
        @AuthenticationPrincipal principal: UserDetails,
        pageable: Pageable,
    ): PageResponse<PurchaseResponse> {
        val buyer = userService.getByEmail(principal.username)
        return PageResponse.from(
            purchaseService.listForBuyer(requireNotNull(buyer.id), pageable),
            PurchaseResponse::from,
        )
    }
}
