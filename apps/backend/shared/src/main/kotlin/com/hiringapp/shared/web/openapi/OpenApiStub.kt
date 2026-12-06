package com.hiringapp.shared.web.openapi

import org.springframework.web.client.RestClient
import java.lang.reflect.Proxy

fun <T : Any> openApiStub(type: Class<T>): T {
    val stub =
        Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { proxy, method, arguments ->
            when (method.name) {
                "equals" -> proxy === arguments?.singleOrNull()
                "hashCode" -> System.identityHashCode(proxy)
                "toString" -> "OpenAPI stub for " + type.simpleName
                else -> throw UnsupportedOperationException(
                    type.simpleName + "." + method.name + " is disabled in the openapi profile.",
                )
            }
        }
    return type.cast(stub)
}

fun openApiRestClientBuilder(): RestClient.Builder =
    RestClient.builder().requestInterceptor { _, _, _ ->
        throw UnsupportedOperationException("Downstream requests are disabled in the openapi profile.")
    }
