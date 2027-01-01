package io.github.velosobr.menulabs.app.orders.data

import io.github.velosobr.menulabs.app.resources.Res

internal const val SOUND_RATE = 44_100
internal const val SOUND_HEADER_BYTES = 44

internal suspend fun readNewOrderSound(): ByteArray = Res.readBytes("files/new_order.wav")
