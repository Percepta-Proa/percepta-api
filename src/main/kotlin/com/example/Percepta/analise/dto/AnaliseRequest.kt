package com.example.Percepta.dto

import org.springframework.web.multipart.MultipartFile

data class AnaliseRequest(
    val foto: MultipartFile,
    val tipoFoto: String,
    val contextoAlvo: String,
    val objetivoAlvo: String
)
