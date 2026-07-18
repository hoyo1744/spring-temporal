package com.failsafe.temporal

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SpringTemporalApplication

fun main(args: Array<String>) {
    runApplication<SpringTemporalApplication>(*args)
}
