package com.failsafe.temporal.interfaces

import com.failsafe.temporal.workflow.PurchaseCommand
import com.failsafe.temporal.workflow.PurchaseStatusView
import com.failsafe.temporal.workflow.PurchaseWorkflow
import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import io.temporal.client.WorkflowStub
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

private const val TASK_QUEUE = "purchase-task-queue"

/**
 * week2 과제의 PurchaseV1Controller에 대응한다.
 *
 * 가장 큰 차이: [Idempotency-Key] 헤더를 그대로 받긴 하지만, 실제 중복 방지는 **orderId를 Temporal
 * 워크플로우 ID로 쓰는 것**만으로 해결된다 — week1의 `IdempotencyRecord` 테이블/유니크 제약이 하던 일을
 * Temporal이 대신한다(같은 워크플로우 ID로 다시 시작을 걸면 기존 실행을 그대로 재사용한다).
 */
@RestController
@RequestMapping("/api/v1/purchases")
class PurchaseController(
    private val workflowClient: WorkflowClient,
) {
    data class PurchaseRequest(
        val orderId: String,
        val amount: Long,
        val pointAmount: Long,
    )

    @PostMapping
    fun purchase(
        @RequestHeader(name = "Idempotency-Key", required = false) idempotencyKey: String?,
        @RequestBody request: PurchaseRequest,
    ): ResponseEntity<PurchaseStatusView> {
        val workflow =
            workflowClient.newWorkflowStub(
                PurchaseWorkflow::class.java,
                WorkflowOptions.newBuilder()
                    .setWorkflowId(request.orderId)
                    .setTaskQueue(TASK_QUEUE)
                    .build(),
            )

        val untyped = WorkflowStub.fromTyped(workflow)
        untyped.start(PurchaseCommand(request.orderId, request.amount, request.pointAmount))

        return try {
            // 결제가 금방 끝나는 경우(대부분)는 여기서 바로 확정 결과를 돌려준다.
            val result = untyped.getResult(3, TimeUnit.SECONDS, PurchaseStatusView::class.java)
            ResponseEntity.status(HttpStatus.OK).body(result)
        } catch (e: TimeoutException) {
            // 3초 안에 안 끝났다 = PG가 회색영역이라 Activity가 백오프하며 재시도 중.
            // week2 과제의 202/PENDING과 동일한 의미 — 다만 여기선 별도 PaymentReconciler 없이
            // 워크플로우 자신이 백그라운드에서 계속 재시도한다.
            ResponseEntity.status(HttpStatus.ACCEPTED).body(workflow.getStatus())
        }
    }

    @GetMapping("/{orderId}")
    fun getPurchase(
        @PathVariable orderId: String,
    ): PurchaseStatusView {
        val workflow = workflowClient.newWorkflowStub(PurchaseWorkflow::class.java, orderId)
        return workflow.getStatus()
    }
}
