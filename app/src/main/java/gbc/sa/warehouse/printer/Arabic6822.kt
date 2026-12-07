package gbc.sa.warehouse.printer

class Arabic6822 : Cloneable {
    companion object {
        private const val f1a = 43
        private const val f2b = 5

        // 43 x 5 array of Char
        private val f3c: Array<CharArray> = Array(f1a) { CharArray(f2b) }
    }

    private fun m0a(bArr: ByteArray): ByteArray {
        val bArr2 = ByteArray(bArr.size)
        for (i in bArr.indices) {
            bArr2[i] = bArr[bArr.size - 1 - i]
        }
        return bArr2
    }

    private fun m1b(bArr: ByteArray, z: Boolean): ByteArray {
        val bArr1 = m0a(bArr)
        val bArr2 = bArr1.clone()
        var i2 = 0
        var i3 = 0
        var i4 = 0
        for (i in bArr1.indices) {
            if (m5b(bArr1[i])) {
                i2++
                if (i4 == 0) {
                    i3 = i
                    i4 = 1
                }
            } else {
                if (i - i3 > 1 && i4 != 0) {
                    i4 = i - 1
                    var i5 = 0
                    for (i4 in i - 1 downTo i3) {
                        bArr2[i4] = bArr1[i3 + i5]
                        i5++
                    }
                }
                i4 = 0
            }
        }
        if (i2 == bArr1.size) {
            i2 = 0
            for (i in bArr1.indices.reversed()) {
                bArr2[i] = bArr1[i2]
                i2++
            }
        }
        return m4a(bArr2, z)
    }

    fun Convert(str: String, z: Boolean): ByteArray {
        f3c[37][0] = '\u063b'
        f3c[37][1] = '\u00e0'
        f3c[37][2] = '\u00e0'
        f3c[37][3] = '\u00e0'
        f3c[37][4] = '\u00e0'
        f3c[38][0] = '\u0099'
        f3c[38][1] = '\u0099'
        f3c[38][2] = '\u009a'
        f3c[38][3] = '\u0099'
        f3c[38][4] = '\u0099'
        f3c[39][0] = '\u009d'
        f3c[39][1] = '\u009e'
        f3c[39][2] = '\u009d'
        f3c[39][3] = '\u009e'
        f3c[39][4] = '\u009d'
        f3c[40][0] = '\u0651'
        f3c[40][1] = '\u00f1'
        f3c[40][2] = '\u00f1'
        f3c[40][3] = '\u00f1'
        f3c[40][4] = '\u00f1'
        f3c[0][0] = '\u0630'
        f3c[0][1] = '\u00d0'
        f3c[0][2] = '\u00d0'
        f3c[0][3] = '\u00d0'
        f3c[0][4] = '\u00d0'
        f3c[1][0] = '\u062f'
        f3c[1][1] = '\u00cf'
        f3c[1][2] = '\u00cf'
        f3c[1][3] = '\u00cf'
        f3c[1][4] = '\u00cf'
        f3c[2][0] = '\u062c'
        f3c[2][1] = '\u00ad'
        f3c[2][2] = '\u00cc'
        f3c[2][3] = '\u00cc'
        f3c[2][4] = '\u00ad'
        f3c[3][0] = '\u062d'
        f3c[3][1] = '\u00ae'
        f3c[3][2] = '\u00cd'
        f3c[3][3] = '\u00cd'
        f3c[3][4] = '\u00ae'
        f3c[4][0] = '\u062e'
        f3c[4][1] = '\u00af'
        f3c[4][2] = '\u00ce'
        f3c[4][3] = '\u00ce'
        f3c[4][4] = '\u00af'
        f3c[5][0] = '\u0647'
        f3c[5][1] = '\u00f3'
        f3c[5][2] = '\u00e7'
        f3c[5][3] = '\u00f4'
        f3c[5][4] = '\u00f3'
        f3c[6][0] = '\u0639'
        f3c[6][1] = '\u00c5'
        f3c[6][2] = '\u00d9'
        f3c[6][3] = '\u00ec'
        f3c[6][4] = '\u00df'
        f3c[7][0] = '\u063a'
        f3c[7][1] = '\u00ed'
        f3c[7][2] = '\u00da'
        f3c[7][3] = '\u00f7'
        f3c[7][4] = '\u00ee'
        f3c[8][0] = '\u0641'
        f3c[8][1] = '\u00ba'
        f3c[8][2] = '\u00e1'
        f3c[8][3] = '\u00e1'
        f3c[8][4] = '\u00ba'
        f3c[9][0] = '\u0642'
        f3c[9][1] = '\u00f8'
        f3c[9][2] = '\u00e2'
        f3c[9][3] = '\u00e2'
        f3c[9][4] = '\u00f8'
        f3c[10][0] = '\u062b'
        f3c[10][1] = '\u00ab'
        f3c[10][2] = '\u00cb'
        f3c[10][3] = '\u00cb'
        f3c[10][4] = '\u00ab'
        f3c[11][0] = '\u0635'
        f3c[11][1] = '\u00be'
        f3c[11][2] = '\u00d5'
        f3c[11][3] = '\u00d5'
        f3c[11][4] = '\u00be'
        f3c[12][0] = '\u0636'
        f3c[12][1] = '\u00eb'
        f3c[12][2] = '\u00d6'
        f3c[12][3] = '\u00d6'
        f3c[12][4] = '\u00eb'
        f3c[13][0] = '\u0637'
        f3c[13][1] = '\u00d7'
        f3c[13][2] = '\u00d7'
        f3c[13][3] = '\u00d7'
        f3c[13][4] = '\u00d7'
        f3c[14][0] = '\u0643'
        f3c[14][1] = '\u00fc'
        f3c[14][2] = '\u00e3'
        f3c[14][3] = '\u00e3'
        f3c[14][4] = '\u00fc'
        f3c[15][0] = '\u0645'
        f3c[15][1] = '\u00ef'
        f3c[15][2] = '\u00e5'
        f3c[15][3] = '\u00e5'
        f3c[15][4] = '\u00ef'
        f3c[16][0] = '\u0646'
        f3c[16][1] = '\u00f2'
        f3c[16][2] = '\u00e6'
        f3c[16][3] = '\u00e6'
        f3c[16][4] = '\u00f2'
        f3c[17][0] = '\u062a'
        f3c[17][1] = '\u00aa'
        f3c[17][2] = '\u00ca'
        f3c[17][3] = '\u00aa'
        f3c[17][4] = '\u00aa'
        f3c[18][0] = '\u0627'
        f3c[18][1] = '\u00a8'
        f3c[18][2] = '\u00c7'
        f3c[18][3] = '\u00a8'
        f3c[18][4] = '\u00c7'
        f3c[19][0] = '\u0644'
        f3c[19][1] = '\u00fb'
        f3c[19][2] = '\u00e4'
        f3c[19][3] = '\u00e4'
        f3c[19][4] = '\u00fb'
        f3c[20][0] = '\u0628'
        f3c[20][1] = '\u00a9'
        f3c[20][2] = '\u00c8'
        f3c[20][3] = '\u00c8'
        f3c[20][4] = '\u00a9'
        f3c[21][0] = '\u064a'
        f3c[21][1] = '\u00f6'
        f3c[21][2] = '\u00ea'
        f3c[21][3] = '\u00ea'
        f3c[21][4] = '\u00fd'
        f3c[22][0] = '\u0633'
        f3c[22][1] = '\u00bc'
        f3c[22][2] = '\u00d3'
        f3c[22][3] = '\u00d3'
        f3c[22][4] = '\u00bc'
        f3c[23][0] = '\u0634'
        f3c[23][1] = '\u00bd'
        f3c[23][2] = '\u00d4'
        f3c[23][3] = '\u00d4'
        f3c[23][4] = '\u00bd'
        f3c[24][0] = '\u0638'
        f3c[24][1] = '\u00d8'
        f3c[24][2] = '\u00d8'
        f3c[24][3] = '\u00d8'
        f3c[24][4] = '\u00d8'
        f3c[25][0] = '\u0632'
        f3c[25][1] = '\u00d2'
        f3c[25][2] = '\u00d2'
        f3c[25][3] = '\u00d2'
        f3c[25][4] = '\u00d2'
        f3c[26][0] = '\u0648'
        f3c[26][1] = '\u00e8'
        f3c[26][2] = '\u00e8'
        f3c[26][3] = '\u00e8'
        f3c[26][4] = '\u00e8'
        f3c[27][0] = '\u0629'
        f3c[27][1] = '\u00c9'
        f3c[27][2] = '\u00c9'
        f3c[27][3] = '\u00c9'
        f3c[27][4] = '\u00c9'
        f3c[28][0] = '\u0649'
        f3c[28][1] = '\u00f5'
        f3c[28][2] = '\u00e9'
        f3c[28][3] = '\u00f5'
        f3c[28][4] = '\u00e9'
        f3c[29][0] = '\u0631'
        f3c[29][1] = '\u00d1'
        f3c[29][2] = '\u00d1'
        f3c[29][3] = '\u00d1'
        f3c[29][4] = '\u00d1'
        f3c[30][0] = '\u0624'
        f3c[30][1] = '\u00c4'
        f3c[30][2] = '\u00c4'
        f3c[30][3] = '\u00c4'
        f3c[30][4] = '\u00c4'
        f3c[31][0] = '\u0621'
        f3c[31][1] = '\u00c1'
        f3c[31][2] = '\u00c3'
        f3c[31][3] = '\u00a5'
        f3c[31][4] = '\u00c1'
        f3c[32][0] = '\u0626'
        f3c[32][1] = '\u00c6'
        f3c[32][2] = '\u00c6'
        f3c[32][3] = '\u00c6'
        f3c[32][4] = '\u00c6'
        f3c[33][0] = '\u0623'
        f3c[33][1] = '\u00a5'
        f3c[33][2] = '\u00c3'
        f3c[33][3] = '\u00a5'
        f3c[33][4] = '\u00c3'
        f3c[34][0] = '\u0622'
        f3c[34][1] = '\u00a2'
        f3c[34][2] = '\u00c2'
        f3c[34][3] = '\u00a2'
        f3c[34][4] = '\u00c2'
        f3c[35][0] = '\u0625'
        f3c[35][1] = '\ufe88'
        f3c[35][2] = '\ufe87'
        f3c[35][3] = '\ufe88'
        f3c[35][4] = '\ufe87'
        f3c[36][0] = '\ufefb'
        f3c[36][1] = '\u009d'
        f3c[36][2] = '\u009e'
        f3c[36][3] = '\u009e'
        f3c[36][4] = '\u009d'
        f3c[41][0] = '\u00f9'
        f3c[41][1] = '\u00f9'
        f3c[41][2] = '\u00fa'
        f3c[41][3] = '\u00f9'
        f3c[41][4] = '\u00f9'
        f3c[42][0] = '\u064b'
        f3c[42][1] = '\u00f1'
        f3c[42][2] = '\u00f1'
        f3c[42][3] = '\u00f1'
        f3c[42][4] = '\u00f1'

        val trimmed = str.trim()
        val sb = StringBuilder()
        var i = 0
        while (i < trimmed.length) {
            val c = trimmed[i]
            if (c != '\u0644') {
                sb.append(c)
            } else if (i == trimmed.length - 1) {
                sb.append(c)
            } else {
                when (trimmed[i + 1]) {
                    '\u0627' -> { sb.append('\u009d'); i++ }
                    '\u0625' -> { sb.append('\u0099'); i++ }
                    '\u0622' -> { sb.append('\u00f9'); i++ }
                    '\u0623' -> { sb.append('\u0099'); i++ }
                    else -> sb.append(c)
                }
            }
            i++
        }
        val str2 = sb.toString().trim()
        val bArr = ByteArray(str2.length)
        i = 0
        while (i < str2.length) {
            var found = false
            var i3 = -1
            for (i4 in 0 until f1a) {
                for (i5 in 0 until f2b) {
                    if (f3c[i4][i5] == str2[i]) {
                        found = true
                        i3 = i4
                        break
                    }
                }
                if (found) break
            }
            if (found) {
                val hasNext = if (i == str2.length - 1) false
                else (m3a(str2[i + 1]) || m6b(str2[i + 1]))
                val hasPrev = if (i == 0) false else m3a(str2[i - 1])
                bArr[i] = when {
                    hasPrev && hasNext -> f3c[i3][3].code.toByte()
                    hasPrev && !hasNext -> f3c[i3][1].code.toByte()
                    !hasPrev && hasNext -> f3c[i3][2].code.toByte()
                    else -> f3c[i3][4].code.toByte()
                }
            } else {
                bArr[i] = str2[i].code.toByte()
            }
            i++
        }
        val b = m1b(bArr, z)
        val bArr2 = ByteArray(b.size * 4)
        var i6 = 0
        for (b2 in b) {
            bArr2[i6] = 27
            bArr2[i6 + 1] = 43
            bArr2[i6 + 2] = 1
            bArr2[i6 + 3] = b2
            i6 += 4
        }
        return bArr2
    }

    fun GetBytes(str: String): ByteArray {
        val toCharArray = str.toCharArray()
        val bArr = ByteArray(toCharArray.size)
        for (i in bArr.indices) {
            bArr[i] = toCharArray[i].code.toByte()
        }
        return bArr
    }

    private fun m2a(b: Byte): Boolean {
        val bArr = byteArrayOf(49, 50, 51, 52, 53, 54, 55, 56, 57, 48, 97, 98, 99, 100, 101, 102, 103, 104, 105, 96)
        return bArr.any { it == b }
    }

    private fun m3a(c: Char): Boolean {
        val cArr = charArrayOf('\u062c', '\u062d', '\u062e', '\u0647', '\u0639', '\u063a', '\u0641', '\u0642', '\u062b', '\u0635', '\u0636', '\u0637', '\u0643', '\u0645', '\u0646', '\u062a', '\u0644', '\u0628', '\u064a', '\u0633', '\u0634', '\u0638', '\u0626', '\u009d')
        return cArr.any { it == c }
    }

    private fun m4a(bArr: ByteArray, z: Boolean): ByteArray {
        for (i in bArr.indices) {
            if (m2a(bArr[i])) {
                bArr[i] = when {
                    bArr[i] == 48.toByte() || bArr[i] == 96.toByte() -> if (z) -80 else 48
                    bArr[i] == 49.toByte() || bArr[i] == 97.toByte() -> if (z) -79 else 49
                    bArr[i] == 50.toByte() || bArr[i] == 98.toByte() -> if (z) -78 else 50
                    bArr[i] == 51.toByte() || bArr[i] == 99.toByte() -> if (z) -77 else 51
                    bArr[i] == 52.toByte() || bArr[i] == 100.toByte() -> if (z) -76 else 52
                    bArr[i] == 53.toByte() || bArr[i] == 101.toByte() -> if (z) -75 else 53
                    bArr[i] == 54.toByte() || bArr[i] == 102.toByte() -> if (z) -74 else 54
                    bArr[i] == 55.toByte() || bArr[i] == 103.toByte() -> if (z) -73 else 55
                    bArr[i] == 56.toByte() || bArr[i] == 104.toByte() -> if (z) -72 else 56
                    bArr[i] == 57.toByte() || bArr[i] == 105.toByte() -> if (z) -71 else 57
                    else -> bArr[i]
                }
            }
        }
        return bArr
    }

    private fun m5b(b: Byte): Boolean {
        val cArr = charArrayOf('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '~', '!', '@', '#', '$', '%', '^', '&', '*', '(', ')', '-', '_', '+', '=', '{', '}', '[', ']', '\\', '|', ':', ';', '<', '>', ',', '.', '/', '?', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669', '\u0660')
        if (cArr.any { it == b.toInt().toChar() }) return true
        val bArr = byteArrayOf(97, 98, 99, 100, 101, 102, 103, 104, 105, 96)
        return bArr.any { it == b }
    }

    private fun m6b(c: Char): Boolean {
        val cArr = charArrayOf('\u0627', '\u0623', '\u0625', '\u0622', '\u062f', '\u0630', '\u0631', '\u0632', '\u0648', '\u0624', '\u0629', '\u0649', '\u0626', '\ufefb', '\ufef9', '\ufef7', '\ufef5')
        return cArr.any { it == c }
    }

    private fun m7c(c: Char): Boolean {
        val cArr = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '\u0660', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669', '.')
        return cArr.any { it == c }
    }
}
