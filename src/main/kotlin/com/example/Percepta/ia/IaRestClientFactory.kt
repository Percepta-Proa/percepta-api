package com.example.Percepta.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import java.net.http.HttpClient
import java.time.Duration

@Component
class IaRestClientFactory(
    @Value("\${ia.timeout.conexao.sg:10}") timeoutConexaoSg: Long,
    @Value("\${ia.timeout.leitura.sg:30}") timeoutLeituraSg: Long,
) {
    private val requestFactory = JdkClientHttpRequestFactory(
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(timeoutConexaoSg))
            .build()
    ).apply { setReadTimeout(Duration.ofSeconds(timeoutLeituraSg)) }

    fun criar(baseUrl: String, headers: Map<String, String> = emptyMap()): RestClient {
        return RestClient.builder()
            .requestFactory(requestFactory)
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeaders {h -> headers.forEach { (nome, valor) -> h.set(nome, valor) }}
            .build()
    }
}