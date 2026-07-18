package com.failsafe.temporal.fake

/** 결제 거절 — 재시도해도 결과가 안 바뀌는, 재시도 불가능한 실패. */
class PaymentDeclinedException(message: String) : RuntimeException(message)

/** PG 일시 장애/처리 중 — 시간이 지나면 결과가 달라질 수 있는, 재시도 가능한 실패. */
class PaymentServerException(message: String) : RuntimeException(message)
