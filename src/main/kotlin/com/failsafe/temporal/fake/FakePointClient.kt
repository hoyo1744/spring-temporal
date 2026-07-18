package com.failsafe.temporal.fake

import org.springframework.stereotype.Component

/** 포인트 외부 시스템을 흉내내는 가짜 클라이언트. */
@Component
class FakePointClient(
    private val scenarioConfig: ScenarioConfig,
) {
    fun accumulate(
        orderId: String,
        amount: Long,
        pointAmount: Long,
    ) {
        if (scenarioConfig.pointMode == PointMode.FAIL) {
            throw PointException("포인트 적립 실패 (orderId=$orderId)")
        }
    }

    fun revoke(
        orderId: String,
        amount: Long,
        pointAmount: Long,
    ) {
        // 데모 단순화를 위해 회수는 항상 성공한다고 가정한다.
    }
}
