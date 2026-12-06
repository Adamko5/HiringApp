package com.hiringapp.shared.web.openapi.annotation

import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION
import kotlin.reflect.KClass

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@Repeatable
annotation class SuccessResponse(
    val status: Int = 200,
    val description: String,
    val implementation: KClass<*>,
)
