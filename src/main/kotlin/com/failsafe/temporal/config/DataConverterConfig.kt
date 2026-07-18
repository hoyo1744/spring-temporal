package com.failsafe.temporal.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import io.temporal.common.converter.DataConverter
import io.temporal.common.converter.DefaultDataConverter
import io.temporal.common.converter.JacksonJsonPayloadConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Temporal의 기본 JSON 변환기는 순수 Jackson(KotlinModule 미등록)이라 Kotlin data class를
 * (기본 생성자가 없다는 이유로) 못 읽는다. Kotlin 생성자 파라미터를 이해하는 ObjectMapper로 교체한다.
 */
@Configuration
class DataConverterConfig {
    @Bean
    fun temporalDataConverter(): DataConverter {
        val objectMapper = ObjectMapper().registerKotlinModule().findAndRegisterModules()
        return DefaultDataConverter.newDefaultInstance()
            .withPayloadConverterOverrides(JacksonJsonPayloadConverter(objectMapper))
    }
}
