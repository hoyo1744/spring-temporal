package com.failsafe.temporal.interfaces

import com.failsafe.temporal.fake.PaymentMode
import com.failsafe.temporal.fake.PointMode
import com.failsafe.temporal.fake.ScenarioConfig
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/** pg-simulator의 시나리오 주입 API에 대응하는, 이 데모 전용 초경량 버전. */
@RestController
@RequestMapping("/api/v1/internal/scenarios")
class ScenarioController(
    private val scenarioConfig: ScenarioConfig,
) {
    @PostMapping("/payment/{mode}")
    fun setPaymentMode(
        @PathVariable mode: PaymentMode,
    ): ResponseEntity<Void> {
        scenarioConfig.paymentMode = mode
        return ResponseEntity.ok().build()
    }

    @PostMapping("/point/{mode}")
    fun setPointMode(
        @PathVariable mode: PointMode,
    ): ResponseEntity<Void> {
        scenarioConfig.pointMode = mode
        return ResponseEntity.ok().build()
    }

    @PostMapping("/reset")
    fun reset(): ResponseEntity<Void> {
        scenarioConfig.reset()
        return ResponseEntity.ok().build()
    }
}
