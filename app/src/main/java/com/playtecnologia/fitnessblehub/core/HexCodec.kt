package com.playtecnologia.fitnessblehub.core

object HexCodec {
    fun encode(bytes: ByteArray): String = bytes.joinToString(separator = " ") { "%02X".format(it) }
}

