package com.failsafe.temporal.activity

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod

@ActivityInterface
interface PurchaseActivities {
    @ActivityMethod
    fun accumulatePoints(
        orderId: String,
        amount: Long,
        pointAmount: Long,
    )

    @ActivityMethod
    fun revokePoints(
        orderId: String,
        amount: Long,
        pointAmount: Long,
    )

    /** 결제를 승인 시도하고, 성공하면 paymentKey를 돌려준다. */
    @ActivityMethod
    fun pay(
        orderId: String,
        amount: Long,
    ): String
}
