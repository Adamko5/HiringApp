package com.hiringapp.employer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class EmployerApplication

fun main(args: Array<String>) {
    runApplication<EmployerApplication>(*args)
}