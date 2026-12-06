package com.movil.app_minerva.domain.usecase

import com.movil.app_minerva.domain.model.InfoArchivo
import com.movil.app_minerva.domain.repository.ArchivoRepository
import javax.inject.Inject

class LeerArchivoUseCase @Inject constructor(private val repository: ArchivoRepository) {
    suspend operator fun invoke(uri: String): Result<InfoArchivo> = repository.leerInfo(uri)
}

class ObtenerMiniaturaUseCase @Inject constructor(private val repository: ArchivoRepository) {
    /** [origen]: URI local (content://) o URL de descarga (https://). */
    suspend operator fun invoke(origen: String, esVideo: Boolean): Result<ByteArray> = repository.miniatura(origen, esVideo)
}
