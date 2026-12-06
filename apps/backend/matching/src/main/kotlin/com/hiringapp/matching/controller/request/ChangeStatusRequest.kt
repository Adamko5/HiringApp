package com.hiringapp.matching.controller.request

data class ChangeStatusRequest(
    val status: String,
    val expectedVersion: Long,
)