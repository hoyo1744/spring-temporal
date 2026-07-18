package com.failsafe.temporal.workflow

import io.temporal.workflow.QueryMethod
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod

@WorkflowInterface
interface PurchaseWorkflow {
    @WorkflowMethod
    fun purchase(command: PurchaseCommand): PurchaseStatusView

    /** 워크플로우가 실행 중이든 끝났든, 지금 상태를 즉시 조회한다 — 별도 Purchase 테이블이 필요 없다. */
    @QueryMethod
    fun getStatus(): PurchaseStatusView
}
