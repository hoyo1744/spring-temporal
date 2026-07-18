package com.failsafe.temporal.workflow

import com.failsafe.temporal.activity.PurchaseActivities
import com.failsafe.temporal.fake.PaymentDeclinedException
import com.failsafe.temporal.fake.PointException
import io.temporal.activity.ActivityOptions
import io.temporal.common.RetryOptions
import io.temporal.failure.ActivityFailure
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Saga
import io.temporal.workflow.Workflow
import java.time.Duration

/**
 * 수동으로 만들었던 PurchaseSaga + PaymentReconciler + PointReconciler 세 개를 이 워크플로우
 * 하나로 대체한다.
 *
 * - `Purchase` DB 테이블(PENDING/REVOKE_PENDING 상태 컬럼) 대신, 이 워크플로우 실행 자체가
 *   Temporal 서버에 durable하게 기록된다 — [getStatus] 쿼리로 언제든 지금 상태를 즉시 읽는다.
 * - `PaymentReconciler`(PENDING을 주기적으로 재조회) 대신, `pay` Activity의 재시도 정책이
 *   자동으로 재조회 역할을 한다 — PG가 SLOW_THEN_SUCCESS(회색영역)면 Temporal이 백오프하며
 *   알아서 다시 부른다.
 * - `PointReconciler`(REVOKE_PENDING을 회수) 대신, [Saga.compensate] 가 등록해둔 보상 함수를
 *   역순으로 실행한다.
 */
@WorkflowImpl(taskQueues = ["purchase-task-queue"])
class PurchaseWorkflowImpl : PurchaseWorkflow {
    private lateinit var status: PurchaseStatusView

    // 포인트 적립 실패(PointException)는 재시도해도 결과가 안 바뀌는 확정적 실패라 재시도하지 않는다.
    private val pointActivities =
        Workflow.newActivityStub(
            PurchaseActivities::class.java,
            ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofSeconds(5))
                .setRetryOptions(
                    RetryOptions.newBuilder()
                        .setDoNotRetry(PointException::class.java.name)
                        .build(),
                )
                .build(),
        )

    // 결제 거절(PaymentDeclinedException)은 재시도 안 함. PaymentServerException(일시 장애/처리중)은
    // 재시도 대상 — 이게 week2 과제의 PaymentReconciler가 하던 일을 대신한다.
    private val paymentActivities =
        Workflow.newActivityStub(
            PurchaseActivities::class.java,
            ActivityOptions.newBuilder()
                .setScheduleToCloseTimeout(Duration.ofSeconds(30))
                .setRetryOptions(
                    RetryOptions.newBuilder()
                        .setInitialInterval(Duration.ofSeconds(1))
                        .setBackoffCoefficient(2.0)
                        .setMaximumInterval(Duration.ofSeconds(5))
                        .setDoNotRetry(PaymentDeclinedException::class.java.name)
                        .build(),
                )
                .build(),
        )

    override fun purchase(command: PurchaseCommand): PurchaseStatusView {
        status = PurchaseStatusView(command.orderId, PurchaseStatus.PENDING, PurchasePointStatus.NONE)

        val saga = Saga(Saga.Options.Builder().setParallelCompensation(false).build())

        try {
            pointActivities.accumulatePoints(command.orderId, command.amount, command.pointAmount)
        } catch (e: ActivityFailure) {
            status = status.copy(status = PurchaseStatus.FAILED)
            return status
        }

        status = status.copy(pointStatus = PurchasePointStatus.ACCUMULATED)
        saga.addCompensation {
            status = status.copy(pointStatus = PurchasePointStatus.REVOKING)
            pointActivities.revokePoints(command.orderId, command.amount, command.pointAmount)
            status = status.copy(pointStatus = PurchasePointStatus.REVOKED)
        }

        return try {
            val paymentKey = paymentActivities.pay(command.orderId, command.amount)
            status = status.copy(status = PurchaseStatus.CONFIRMED, paymentKey = paymentKey)
            status
        } catch (e: ActivityFailure) {
            saga.compensate()
            status = status.copy(status = PurchaseStatus.FAILED)
            status
        }
    }

    override fun getStatus(): PurchaseStatusView = status
}
