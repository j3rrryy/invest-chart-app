package com.example.investchartapp.network

import android.util.Log
import io.grpc.CallOptions
import io.grpc.Channel
import io.grpc.ClientCall
import io.grpc.ClientInterceptor
import io.grpc.Metadata
import io.grpc.MethodDescriptor
import io.grpc.okhttp.OkHttpChannelBuilder
import io.grpc.stub.MetadataUtils
import ru.tinkoff.piapi.core.InvestApi
import java.io.IOException
import java.time.Duration
import java.util.Properties
import java.util.concurrent.TimeUnit

class InvestApiBuilder private constructor(
    private val token: String,
    private val appName: String,
    private val config: Properties
) {

    companion object {
        private const val CONFIG_FILE = "config.properties"

        @Throws(IOException::class)
        fun fromConfig(): InvestApiBuilder {
            val props = Properties().apply {
                threadContextClassLoader()?.getResourceAsStream(CONFIG_FILE)?.use { load(it) }
                    ?: throw IOException("Could not load $CONFIG_FILE from classpath")
            }
            Log.d("InvestApiBuilder", "Loaded config: $props")
            val token = props["invest.api.token"].toString()
            val appName = props["app.name"].toString()
            return InvestApiBuilder(token, appName, props)
        }

        private fun threadContextClassLoader() = Thread.currentThread().contextClassLoader
    }

    fun build(): InvestApi {
        val channel = createChannel()
        return InvestApi.create(channel)
    }

    private fun createChannel(): Channel {
        val headers = Metadata().apply {
            InvestApi.addAuthHeader(this, token)
            InvestApi.addAppNameHeader(this, appName)
        }

        return OkHttpChannelBuilder
            .forTarget(config.getProperty("invest.api.target"))
            .intercept(
                MetadataUtils.newAttachHeadersInterceptor(headers),
                TimeoutInterceptor(Duration.ofSeconds(20))
            )
            .useTransportSecurity()
            .keepAliveTimeout(10, TimeUnit.SECONDS)
            .maxInboundMessageSize(16 * 1_048_576)
            .build()
    }

    private class TimeoutInterceptor(
        private val timeout: Duration
    ) : ClientInterceptor {
        override fun <ReqT, RespT> interceptCall(
            method: MethodDescriptor<ReqT, RespT>,
            callOptions: CallOptions,
            next: Channel
        ): ClientCall<ReqT, RespT> {
            val opts = if (method.type == MethodDescriptor.MethodType.UNARY) {
                callOptions.withDeadlineAfter(timeout.toMillis(), TimeUnit.MILLISECONDS)
            } else callOptions
            return next.newCall(method, opts)
        }
    }
}
