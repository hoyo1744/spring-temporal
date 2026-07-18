package com.failsafe.temporal.activity

import com.failsafe.temporal.fake.FakePaymentClient
import com.failsafe.temporal.fake.FakePointClient
import io.temporal.spring.boot.ActivityImpl
import org.springframework.stereotype.Component

/**
 * 실제 외부 호출(가짜 클라이언트)을 감싸는 Activity 구현.
 *
 * 여기서 던지는 예외의 재시도 가능 여부는 이 클래스가 아니라, 워크플로우가 Activity 스텁을 만들 때
 * [io.temporal.common.RetryOptions.setDoNotRetry] 로 선언한다 — Activity 자체는 그냥 실패를 그대로
 * 던지기만 하면 된다.
 */
@Component
@ActivityImpl(taskQueues = ["purchase-task-queue"])
class PurchaseActivitiesImpl(
    private val pointClient: FakePointClient,
    private val paymentClient: FakePaymentClient,
) : PurchaseActivities {
    override fun accumulatePoints(
        orderId: String,
        amount: Long,
        pointAmount: Long,
    ) {
        pointClient.accumulate(orderId, amount, pointAmount)
    }

    override fun revokePoints(
        orderId: String,
        amount: Long,
        pointAmount: Long,
    ) {
        pointClient.revoke(orderId, amount, pointAmount)
    }

    override fun pay(
        orderId: String,
        amount: Long,
    ): String = paymentClient.pay(orderId, amount)
}
