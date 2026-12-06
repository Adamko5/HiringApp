package com.hiringapp.shared.web.problem

import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail

abstract class SharedRestExceptionHandler {
    protected fun problemDetail(
        status: HttpStatusCode,
        title: String,
        detail: String,
    ): ProblemDetail =
        ProblemDetail.forStatusAndDetail(status, detail).apply {
            this.title = title
        }
}
