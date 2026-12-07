package gbc.sa.warehouse.printer

class PBXArabic {
    companion object {
        private var f7a = 41
        private var f8b = 5
    }

    private var f9c: Array<CharArray> =
        Array(f7a) { CharArray(f8b) }
    private fun m16a(bArr: ByteArray): ByteArray {
        val bArr2 = ByteArray(bArr.size)
        for (i in bArr.indices) {
            bArr2[i] = bArr[bArr.size - 1 - i]
        }
        return bArr2
    }

    private fun m17b(bArr: ByteArray, z: Boolean): ByteArray {
        val a = m16a(bArr)
        val bArr2 = a.clone()
        var i2 = 0
        var i3 = 0
        var i4 = 0
        for (i in a.indices) {
            if (m21b(a[i])) {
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
                        bArr2[i4] = a[i3 + i5]
                        i5++
                    }
                }
                i4 = 0
            }
        }
        if (i2 == a.size) {
            i2 = 0
            for (i in a.indices.reversed()) {
                bArr2[i] = a[i2]
                i2++
            }
        }
        return m20a(bArr2, z)
    }

    fun Convert(str: String, z: Boolean): ByteArray {
        f9c[0][0] = '\u0630'
        f9c[0][1] = 'g'
        f9c[0][2] = 'g'
        f9c[0][3] = 'g'
        f9c[0][4] = 'g'
        f9c[1][0] = '\u062f'
        f9c[1][1] = 'e'
        f9c[1][2] = 'e'
        f9c[1][3] = 'e'
        f9c[1][4] = 'e'
        f9c[2][0] = '\u062c'
        f9c[2][1] = 'W'
        f9c[2][2] = 'U'
        f9c[2][3] = 'U'
        f9c[2][4] = 'X'
        f9c[3][0] = '\u062d'
        f9c[3][1] = '\\'
        f9c[3][2] = 'Y'
        f9c[3][3] = 'Y'
        f9c[3][4] = '`'
        f9c[4][0] = '\u062e'
        f9c[4][1] = 'a'
        f9c[4][2] = 'a'
        f9c[4][3] = 'a'
        f9c[4][4] = 'd'
        f9c[5][0] = '\u0647'
        f9c[5][1] = '\u00aa'
        f9c[5][2] = '\u00a8'
        f9c[5][3] = '\u00a9'
        f9c[5][4] = '\u00ab'
        f9c[6][0] = '\u0639'
        f9c[6][1] = '\u008a'
        f9c[6][2] = '\u0088'
        f9c[6][3] = '\u0089'
        f9c[6][4] = '\u008b'
        f9c[7][0] = '\u063a'
        f9c[7][1] = '\u008e'
        f9c[7][2] = '\u008c'
        f9c[7][3] = '\u008d'
        f9c[7][4] = '\u008f'
        f9c[8][0] = '\u0641'
        f9c[8][1] = '\u0092'
        f9c[8][2] = '\u0090'
        f9c[8][3] = '\u0091'
        f9c[8][4] = '\u0093'
        f9c[9][0] = '\u0642'
        f9c[9][1] = '\u0096'
        f9c[9][2] = '\u0094'
        f9c[9][3] = '\u0095'
        f9c[9][4] = '\u0097'
        f9c[10][0] = '\u062b'
        f9c[10][1] = 'S'
        f9c[10][2] = 'Q'
        f9c[10][3] = 'R'
        f9c[10][4] = 'T'
        f9c[11][0] = '\u0635'
        f9c[11][1] = 'w'
        f9c[11][2] = 'u'
        f9c[11][3] = 'v'
        f9c[11][4] = 'x'
        f9c[12][0] = '\u0636'
        f9c[12][1] = '|'
        f9c[12][2] = 'y'
        f9c[12][3] = 'z'
        f9c[12][4] = '~'
        f9c[13][0] = '\u0637'
        f9c[13][1] = '\u0083'
        f9c[13][2] = '\u0081'
        f9c[13][3] = '\u0082'
        f9c[13][4] = '\u0080'
        f9c[14][0] = '\u0643'
        f9c[14][1] = '\u009a'
        f9c[14][2] = '\u0098'
        f9c[14][3] = '\u0099'
        f9c[14][4] = '\u009b'
        f9c[15][0] = '\u0645'
        f9c[15][1] = '\u00a2'
        f9c[15][2] = '\u00a1'
        f9c[15][3] = '\u00a1'
        f9c[15][4] = '\u00a3'
        f9c[16][0] = '\u0646'
        f9c[16][1] = '\u00a6'
        f9c[16][2] = '\u00a4'
        f9c[16][3] = '\u00a5'
        f9c[16][4] = '\u00a7'
        f9c[17][0] = '\u062a'
        f9c[17][1] = 'O'
        f9c[17][2] = 'M'
        f9c[17][3] = 'N'
        f9c[17][4] = 'P'
        f9c[18][0] = '\u0627'
        f9c[18][1] = 'B'
        f9c[18][2] = 'A'
        f9c[18][3] = 'B'
        f9c[18][4] = 'A'
        f9c[19][0] = '\u0644'
        f9c[19][1] = '\u009e'
        f9c[19][2] = '\u009c'
        f9c[19][3] = '\u009d'
        f9c[19][4] = '\u009f'
        f9c[20][0] = '\u0628'
        f9c[20][1] = 'K'
        f9c[20][2] = 'I'
        f9c[20][3] = 'J'
        f9c[20][4] = 'L'
        f9c[21][0] = '\u064a'
        f9c[21][1] = '\u00b0'
        f9c[21][2] = '\u00ae'
        f9c[21][3] = '\u00af'
        f9c[21][4] = '\u00b1'
        f9c[22][0] = '\u0633'
        f9c[22][1] = 'o'
        f9c[22][2] = 'm'
        f9c[22][3] = 'n'
        f9c[22][4] = 'p'
        f9c[23][0] = '\u0634'
        f9c[23][1] = 's'
        f9c[23][2] = 'q'
        f9c[23][3] = 'r'
        f9c[23][4] = 't'
        f9c[24][0] = '\u0638'
        f9c[24][1] = '\u0085'
        f9c[24][2] = '\u0087'
        f9c[24][3] = '\u0086'
        f9c[24][4] = '\u0084'
        f9c[25][0] = '\u0632'
        f9c[25][1] = 'l'
        f9c[25][2] = 'k'
        f9c[25][3] = 'l'
        f9c[25][4] = 'k'
        f9c[26][0] = '\u0648'
        f9c[26][1] = '\u00ad'
        f9c[26][2] = '\u00ac'
        f9c[26][3] = '\u00ad'
        f9c[26][4] = '\u00ac'
        f9c[27][0] = '\u0629'
        f9c[27][1] = '\u00b3'
        f9c[27][2] = '\u00b2'
        f9c[27][3] = '\u00b2'
        f9c[27][4] = '\u00b2'
        f9c[28][0] = '\u0649'
        f9c[28][1] = '\u00b4'
        f9c[28][2] = '\u00b5'
        f9c[28][3] = '\u00b4'
        f9c[28][4] = '\u00b5'
        f9c[29][0] = '\u0631'
        f9c[29][1] = 'j'
        f9c[29][2] = 'i'
        f9c[29][3] = 'j'
        f9c[29][4] = 'i'
        f9c[30][0] = '\u0624'
        f9c[30][1] = '\u00bc'
        f9c[30][2] = '\u00bb'
        f9c[30][3] = '\u00bc'
        f9c[30][4] = '\u00bb'
        f9c[31][0] = '\u0621'
        f9c[31][1] = '\u0089'
        f9c[31][2] = '\u0088'
        f9c[31][3] = '\u0089'
        f9c[31][4] = '\u0088'
        f9c[32][0] = '\u0626'
        f9c[32][1] = '\u00b9'
        f9c[32][2] = '\u00b7'
        f9c[32][3] = '\u00b8'
        f9c[32][4] = '\u00ba'
        f9c[33][0] = '\u0623'
        f9c[33][1] = 'D'
        f9c[33][2] = 'C'
        f9c[33][3] = 'D'
        f9c[33][4] = 'C'
        f9c[34][0] = '\u0622'
        f9c[34][1] = 'F'
        f9c[34][2] = 'E'
        f9c[34][3] = 'F'
        f9c[34][4] = 'E'
        f9c[35][0] = '\u0625'
        f9c[35][1] = 'H'
        f9c[35][2] = 'G'
        f9c[35][3] = 'H'
        f9c[35][4] = 'G'
        f9c[36][0] = '\ufefb'
        f9c[36][1] = '\u00be'
        f9c[36][2] = '\u00bd'
        f9c[36][3] = '\u00be'
        f9c[36][4] = '\u00bd'
        f9c[37][0] = '\ufef9'
        f9c[37][1] = '\u00c4'
        f9c[37][2] = '\u00c3'
        f9c[37][3] = '\u00c4'
        f9c[37][4] = '\u00c3'
        f9c[38][0] = '\ufef7'
        f9c[38][1] = '\u00c1'
        f9c[38][2] = '\u00c2'
        f9c[38][3] = '\u00c1'
        f9c[38][4] = '\u00c2'
        f9c[39][0] = '\ufef5'
        f9c[39][1] = '\u00c0'
        f9c[39][2] = '\u00bf'
        f9c[39][3] = '\u00c0'
        f9c[39][4] = '\u00bf'
        f9c[40][0] = '\u064b'
        f9c[40][1] = '='
        f9c[40][2] = '='
        f9c[40][3] = '='
        f9c[40][4] = '='

        val sb = StringBuilder()
        var i = 0
        while (i < str.length) {
            val c = str[i]
            if (c != '\u0644') {
                sb.append(c)
            } else if (i == str.length - 1) {
                sb.append(c)
            } else {
                when (str[i + 1]) {
                    '\u0627' -> { sb.append('\ufefb'); i++ }
                    '\u0625' -> { sb.append('\ufef9'); i++ }
                    '\u0622' -> { sb.append('\ufef5'); i++ }
                    '\u0623' -> { sb.append('\ufef7'); i++ }
                    else -> sb.append(c)
                }
            }
            i++
        }
        val str2 = sb.toString()
        val bArr = ByteArray(str2.length)
        i = 0
        while (i < str2.length) {
            var found = false
            var i3 = -1
            for (i4 in 0 until f7a) {
                for (i5 in 0 until f8b) {
                    if (f9c[i4][i5] == str2[i]) {
                        found = true
                        i3 = i4
                        break
                    }
                }
                if (found) break
            }
            if (found) {
                val hasNext = if (i == str2.length - 1) false
                else (m19a(str2[i + 1]) || m22b(str2[i + 1]))
                val hasPrev = if (i == 0) false else m19a(str2[i - 1])
                bArr[i] = when {
                    hasPrev && hasNext -> f9c[i3][3].code.toByte()
                    hasPrev && !hasNext -> f9c[i3][1].code.toByte()
                    !hasPrev && hasNext -> f9c[i3][2].code.toByte()
                    else -> f9c[i3][4].code.toByte()
                }
            } else {
                bArr[i] = str2[i].code.toByte()
            }
            i++
        }
        return m17b(bArr, z)
    }

    fun GetBytes(str: String): ByteArray {
        val toCharArray = str.toCharArray()
        val bArr = ByteArray(toCharArray.size)
        for (i in bArr.indices) {
            bArr[i] = toCharArray[i].code.toByte()
        }
        return bArr
    }

    private fun m18a(b: Byte): Boolean {
        val bArr = byteArrayOf(49, 50, 51, 52, 53, 54, 55, 56, 57, 48, 97, 98, 99, 100, 101, 102, 103, 104, 105, 96)
        return bArr.any { it == b }
    }

    private fun m19a(c: Char): Boolean {
        val cArr = charArrayOf('\u062c', '\u062d', '\u062e', '\u0647', '\u0639', '\u063a', '\u0641', '\u0642', '\u062b', '\u0635', '\u0636', '\u0637', '\u0643', '\u0645', '\u0646', '\u062a', '\u0644', '\u0628', '\u064a', '\u0633', '\u0634', '\u0638', '\u0626')
        return cArr.any { it == c }
    }

    private fun m20a(bArr: ByteArray, z: Boolean): ByteArray {
        for (i in bArr.indices) {
            if (m18a(bArr[i])) {
                bArr[i] = when {
                    bArr[i] == 48.toByte() || bArr[i] == 96.toByte() -> if (z) 48 else -48
                    bArr[i] == 49.toByte() || bArr[i] == 97.toByte() -> if (z) 49 else -47
                    bArr[i] == 50.toByte() || bArr[i] == 98.toByte() -> if (z) 50 else -46
                    bArr[i] == 51.toByte() || bArr[i] == 99.toByte() -> if (z) 51 else -45
                    bArr[i] == 52.toByte() || bArr[i] == 100.toByte() -> if (z) 52 else -44
                    bArr[i] == 53.toByte() || bArr[i] == 101.toByte() -> if (z) 53 else -43
                    bArr[i] == 54.toByte() || bArr[i] == 102.toByte() -> if (z) 54 else -42
                    bArr[i] == 55.toByte() || bArr[i] == 103.toByte() -> if (z) -73 else 55
                    bArr[i] == 56.toByte() || bArr[i] == 104.toByte() -> if (z) 56 else -40
                    bArr[i] == 57.toByte() || bArr[i] == 105.toByte() -> if (z) 57 else -39
                    else -> bArr[i]
                }
            }
        }
        return bArr
    }

    private fun m21b(b: Byte): Boolean {
        val cArr = charArrayOf('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '~', '!', '@', '#', '$', '%', '^', '&', '*', '(', ')', '-', '_', '+', '=', '{', '}', '[', ']', '\\', '|', ':', ';', '<', '>', ',', '.', '/', '?', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669', '\u0660')
        if (cArr.any { it == b.toInt().toChar() }) return true
        val bArr = byteArrayOf(97, 98, 99, 100, 101, 102, 103, 104, 105, 96)
        return bArr.any { it == b }
    }

    private fun m22b(c: Char): Boolean {
        val cArr = charArrayOf('\u0627', '\u0623', '\u0625', '\u0622', '\u062f', '\u0630', '\u0631', '\u0632', '\u0648', '\u0624', '\u0629', '\u0649', '\u0626', '\ufefb', '\ufef9', '\ufef7', '\ufef5')
        return cArr.any { it == c }
    }

    private fun m23c(c: Char): Boolean {
        val cArr = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '\u0660', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669', '.')
        return cArr.any { it == c }
    }
}
