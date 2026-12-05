package com.movil.app_minerva.data.remote.dto

/** Página de resultados de los endpoints de lista: data = { items, nextKey }. */
data class ListaDto<T>(
    val items: List<T>?,
    val nextKey: String? = null
)
