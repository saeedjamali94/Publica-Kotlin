package com.reportagemarket.order

enum class OrderStatus {
    /** Buyer has built a cart-style order but has not paid yet. */
    PENDING,

    /** Payment succeeded; purchases granted. */
    PAID,

    /** Payment failed or order was cancelled. */
    CANCELLED,

    /** Refund issued by admin. Purchases revoked. */
    REFUNDED,
}
