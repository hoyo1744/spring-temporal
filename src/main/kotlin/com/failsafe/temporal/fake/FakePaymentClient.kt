package com.failsafe.temporal.fake

import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * PG 외부 시스템을 흉내내는 가짜 클라이언트.
 *
 * [PaymentMode.SLOW_THEN_SUCCESS]는 "결제 직후엔 불확정(회색영역)이었다가, 몇 번의 재시도 뒤에야
 * 결과가 확정되는" week2 과제의 PENDING 상황을 재현한다 — 다만 여기서는 별도 보정 배치 없이,
 * Temporal Activity 의 재시도 정책이 이 재조회를 대신한다.
 */
@Component
class FakePaymentClient(
    private val scenarioConfig: ScenarioConfig,
) {
    private val attemptCounts = ConcurrentHashMap<String, AtomicInteger>()

    fun pay(
        orderId: String,
        amount: Long,
    ): String =
        when (scenarioConfig.paymentMode) {
            PaymentMode.SUCCESS -> "PK-$orderId"
            PaymentMode.DECLINE -> throw PaymentDeclinedException("PG가 결제를 거절했습니다 (orderId=$orderId)")
            PaymentMode.SERVER_ERROR -> throw PaymentServerException("PG 서버 오류 (orderId=$orderId)")
            PaymentMode.SLOW_THEN_SUCCESS -> {
                val attempt = attemptCounts.computeIfAbsent(orderId) { AtomicInteger(0) }.incrementAndGet()
                if (attempt <= scenarioConfig.slowResolvesAfterAttempts) {
                    throw PaymentServerException("PG 처리 중... (orderId=$orderId, attempt=$attempt)")
                }
                "PK-$orderId"
            }
        }
}
