package com.failsafe.temporal.workflow

enum class PurchaseStatus { PENDING, CONFIRMED, FAILED }

enum class PurchasePointStatus { NONE, ACCUMULATED, REVOKING, REVOKED }

data class PurchaseCommand(
    val orderId: String,
    val amount: Long,
    val pointAmount: Long,
)

data class PurchaseStatusView(
    val orderId: String,
    val status: PurchaseStatus,
    val pointStatus: PurchasePointStatus,
    val paymentKey: String? = null,
)
