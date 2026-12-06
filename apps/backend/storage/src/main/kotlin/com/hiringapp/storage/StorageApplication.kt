package com.hiringapp.storage

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class StorageApplication

fun main(args: Array<String>) {
    runApplication<StorageApplication>(*args)
}
