package com.hiringapp.email

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class EmailApplication

fun main(args: Array<String>) {
    runApplication<EmailApplication>(*args)
}