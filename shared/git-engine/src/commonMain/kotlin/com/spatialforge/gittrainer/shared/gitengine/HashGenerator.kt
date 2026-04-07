package com.spatialforge.gittrainer.shared.gitengine

object HashGenerator {
    fun sha1(data: String): String = sha1(data.encodeToByteArray())

    fun sha1(data: ByteArray): String {
        val padded = data.withSha1Padding()
        var h0 = 0x67452301
        var h1 = 0xEFCDAB89.toInt()
        var h2 = 0x98BADCFE.toInt()
        var h3 = 0x10325476
        var h4 = 0xC3D2E1F0.toInt()
        val words = IntArray(WORDS_PER_CHUNK)

        for (chunkStart in padded.indices step CHUNK_SIZE_BYTES) {
            for (index in 0 until 16) {
                val byteIndex = chunkStart + index * 4
                words[index] =
                    ((padded[byteIndex].toInt() and BYTE_MASK) shl 24) or
                        ((padded[byteIndex + 1].toInt() and BYTE_MASK) shl 16) or
                        ((padded[byteIndex + 2].toInt() and BYTE_MASK) shl 8) or
                        (padded[byteIndex + 3].toInt() and BYTE_MASK)
            }

            for (index in 16 until WORDS_PER_CHUNK) {
                words[index] =
                    (words[index - 3] xor words[index - 8] xor words[index - 14] xor words[index - 16])
                        .rotateLeft(bits = 1)
            }

            var a = h0
            var b = h1
            var c = h2
            var d = h3
            var e = h4

            for (index in 0 until WORDS_PER_CHUNK) {
                val (f, k) = when (index) {
                    in 0..19 -> ((b and c) or (b.inv() and d)) to 0x5A827999
                    in 20..39 -> (b xor c xor d) to 0x6ED9EBA1
                    in 40..59 -> ((b and c) or (b and d) or (c and d)) to 0x8F1BBCDC.toInt()
                    else -> (b xor c xor d) to 0xCA62C1D6.toInt()
                }

                val temp = a.rotateLeft(bits = 5) + f + e + k + words[index]
                e = d
                d = c
                c = b.rotateLeft(bits = 30)
                b = a
                a = temp
            }

            h0 += a
            h1 += b
            h2 += c
            h3 += d
            h4 += e
        }

        return intArrayOf(h0, h1, h2, h3, h4).toHexString()
    }

    private fun ByteArray.withSha1Padding(): ByteArray {
        val originalBitLength = size.toLong() * BITS_PER_BYTE
        val sizeWithMarker = size + 1
        val paddingSize = (SHA1_LENGTH_MODULO_BYTES - (sizeWithMarker % CHUNK_SIZE_BYTES) + CHUNK_SIZE_BYTES) %
            CHUNK_SIZE_BYTES
        val padded = ByteArray(sizeWithMarker + paddingSize + LENGTH_BYTES)

        copyInto(destination = padded)
        padded[size] = 0x80.toByte()

        for (index in 0 until LENGTH_BYTES) {
            padded[padded.lastIndex - index] = ((originalBitLength ushr (index * BITS_PER_BYTE)) and BYTE_MASK.toLong()).toByte()
        }

        return padded
    }

    private fun Int.rotateLeft(bits: Int): Int = (this shl bits) or (this ushr (Int.SIZE_BITS - bits))

    private fun IntArray.toHexString(): String = buildString(capacity = SHA1_HEX_LENGTH) {
        for (word in this@toHexString) {
            for (shift in 24 downTo 0 step BITS_PER_BYTE) {
                val byteValue = ((word.toLong() ushr shift) and BYTE_MASK.toLong()).toInt()
                append(HEX_DIGITS[byteValue / 16])
                append(HEX_DIGITS[byteValue % 16])
            }
        }
    }

    private const val BITS_PER_BYTE = 8
    private const val BYTE_MASK = 0xFF
    private const val CHUNK_SIZE_BYTES = 64
    private const val LENGTH_BYTES = 8
    private const val SHA1_LENGTH_MODULO_BYTES = 56
    private const val WORDS_PER_CHUNK = 80
    private const val SHA1_HEX_LENGTH = 40
    private const val HEX_DIGITS = "0123456789abcdef"
}
