package com.hiringapp.shared.web.openapi.annotation

import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@Repeatable
annotation class ProblemResponse(
    val status: Int,
    val description: String,
)
