package com.reportagemarket.reportage

enum class ReportageStatus {
    /** Vendor is still editing. Not visible publicly. */
    DRAFT,

    /** Submitted by vendor, awaiting admin moderation. */
    PENDING_REVIEW,

    /** Live in the marketplace, can be purchased. */
    PUBLISHED,

    /** Vendor or admin retired it. Existing purchases still readable. */
    ARCHIVED,

    /** Rejected by admin moderation. */
    REJECTED,
}
