package com.example.Percepta.controller

import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.service.ServiceAnalise
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/analises")
class AnaliseController(
    private val serviceAnalise: ServiceAnalise
) {
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.OK)
    fun criar(
        @RequestParam(required = false) objetivoId: String?,
        @RequestParam(required = false) contextoId: String?,
        @RequestParam(required = false) foto: MultipartFile?
    ): AnaliseResponse = serviceAnalise.criar(objetivoId, contextoId, foto)
}
