package com.movil.app_minerva.presentation.common

import java.util.Locale

/** S/ 42.00 */
fun Double.soles(): String = "S/ " + String.format(Locale.US, "%.2f", this)

/** 4.80 kg */
fun Double.kg(decimales: Int = 2): String = String.format(Locale.US, "%.${decimales}f kg", this)

fun Double.formato(decimales: Int = 2): String = String.format(Locale.US, "%.${decimales}f", this)

/** 958123456 -> 958 123 456 */
fun String.telefonoFormateado(): String = chunked(3).joinToString(" ")
