package com.failsafe.temporal.fake

import org.springframework.stereotype.Component

enum class PaymentMode {
    SUCCESS,
    DECLINE,
    SERVER_ERROR,
    SLOW_THEN_SUCCESS,
}

enum class PointMode {
    SUCCESS,
    FAIL,
}

/**
 * 가짜 외부 시스템(포인트/결제)의 동작을 런타임에 바꾸기 위한 시나리오 스위치.
 * pg-simulator의 시나리오 주입 API와 같은 역할을 하는, 이 프로젝트 전용 초경량 버전.
 */
@Component
class ScenarioConfig {
    @Volatile
    var paymentMode: PaymentMode = PaymentMode.SUCCESS

    @Volatile
    var pointMode: PointMode = PointMode.SUCCESS

    @Volatile
    var slowResolvesAfterAttempts: Int = 3

    fun reset() {
        paymentMode = PaymentMode.SUCCESS
        pointMode = PointMode.SUCCESS
        slowResolvesAfterAttempts = 3
    }
}
