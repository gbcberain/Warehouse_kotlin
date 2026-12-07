package gbc.sa.warehouse.printer

class UnicodeArabic {
    companion object {
        private var f13a = 40
        private var f14b = 5
    }

    enum class IntermecPrinterType {
        FP, IPL
    }

    private var f15c: Array<CharArray> =
        Array(f13a) { CharArray(f14b) }

    private fun m24a(cArr: CharArray): String {
        if (cArr.isEmpty()) return ""
        val sb = StringBuilder()
        for (c in cArr) {
            sb.append("CHR$(").append(c.code).append(")+")
        }
        return sb.substring(0, sb.length - 1)
    }

    private fun m25b(c: Char): Char {
        val cArr = charArrayOf('\u0660', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669')
        val cArr2 = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        for (i in 0 until 10) {
            if (c == cArr2[i]) return cArr[i]
        }
        return c
    }

    private fun m26b(cArr: CharArray): CharArray {
        val cArr2 = CharArray(cArr.size)
        for (i in cArr.indices) {
            cArr2[i] = cArr[cArr.size - 1 - i]
        }
        return cArr2
    }

    private fun m27b(cArr: CharArray, z: Boolean): CharArray {
        val b = m26b(cArr)
        val cArr2 = b.clone()
        var i2 = 0
        var i3 = 0
        var i4 = 0
        for (i in b.indices) {
            if (m30a(b[i])) {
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
                        cArr2[i4] = b[i3 + i5]
                        i5++
                    }
                }
                i4 = 0
            }
        }
        if (i2 == b.size) {
            i2 = 0
            for (i in b.indices.reversed()) {
                cArr2[i] = b[i2]
                i2++
            }
        }
        return m31a(cArr2, z)
    }

    private fun m28d(c: Char): Boolean {
        val cArr = charArrayOf('\u062c', '\u062d', '\u062e', '\u0647', '\u0639', '\u063a', '\u0641', '\u0642', '\u062b', '\u0635', '\u0636', '\u0637', '\u0643', '\u0645', '\u0646', '\u062a', '\u0644', '\u0628', '\u064a', '\u0633', '\u0634', '\u0638', '\u0626')
        return cArr.any { it == c }
    }

    private fun m29e(c: Char): Boolean {
        val cArr = charArrayOf('\u0627', '\u0623', '\u0625', '\u0622', '\u062f', '\u0630', '\u0631', '\u0632', '\u0648', '\u0624', '\u0629', '\u0649', '\ufefb', '\ufef9', '\ufef7', '\ufef5', '\u0626')
        return cArr.any { it == c }
    }

    fun Convert(str: String, z: Boolean): String {
        f15c[0][0] = '\u0630'
        f15c[0][1] = '\ufeac'
        f15c[0][2] = '\ufeab'
        f15c[0][3] = '\ufeac'
        f15c[0][4] = '\ufeab'
        f15c[1][0] = '\u062f'
        f15c[1][1] = '\ufeaa'
        f15c[1][2] = '\ufea9'
        f15c[1][3] = '\ufeaa'
        f15c[1][4] = '\ufea9'
        f15c[2][0] = '\u062c'
        f15c[2][1] = '\ufe9e'
        f15c[2][2] = '\ufe9f'
        f15c[2][3] = '\ufea0'
        f15c[2][4] = '\ufe9d'
        f15c[3][0] = '\u062d'
        f15c[3][1] = '\ufea2'
        f15c[3][2] = '\ufea3'
        f15c[3][3] = '\ufea4'
        f15c[3][4] = '\ufea1'
        f15c[4][0] = '\u062e'
        f15c[4][1] = '\ufea6'
        f15c[4][2] = '\ufea7'
        f15c[4][3] = '\ufea8'
        f15c[4][4] = '\ufea5'
        f15c[5][0] = '\u0647'
        f15c[5][1] = '\ufeea'
        f15c[5][2] = '\ufeeb'
        f15c[5][3] = '\ufeec'
        f15c[5][4] = '\ufee9'
        f15c[6][0] = '\u0639'
        f15c[6][1] = '\ufeca'
        f15c[6][2] = '\ufecb'
        f15c[6][3] = '\ufecc'
        f15c[6][4] = '\ufec9'
        f15c[7][0] = '\u063a'
        f15c[7][1] = '\ufece'
        f15c[7][2] = '\ufecf'
        f15c[7][3] = '\ufed0'
        f15c[7][4] = '\ufecd'
        f15c[8][0] = '\u0641'
        f15c[8][1] = '\ufed2'
        f15c[8][2] = '\ufed3'
        f15c[8][3] = '\ufed4'
        f15c[8][4] = '\ufed1'
        f15c[9][0] = '\u0642'
        f15c[9][1] = '\ufed6'
        f15c[9][2] = '\ufed7'
        f15c[9][3] = '\ufed8'
        f15c[9][4] = '\ufed5'
        f15c[10][0] = '\u062b'
        f15c[10][1] = '\ufe9a'
        f15c[10][2] = '\ufe9b'
        f15c[10][3] = '\ufe9c'
        f15c[10][4] = '\ufe99'
        f15c[11][0] = '\u0635'
        f15c[11][1] = '\ufeba'
        f15c[11][2] = '\ufebb'
        f15c[11][3] = '\ufebc'
        f15c[11][4] = '\ufeb9'
        f15c[12][0] = '\u0636'
        f15c[12][1] = '\ufebe'
        f15c[12][2] = '\ufebf'
        f15c[12][3] = '\ufec0'
        f15c[12][4] = '\ufebd'
        f15c[13][0] = '\u0637'
        f15c[13][1] = '\ufec2'
        f15c[13][2] = '\ufec3'
        f15c[13][3] = '\ufec4'
        f15c[13][4] = '\ufec1'
        f15c[14][0] = '\u0643'
        f15c[14][1] = '\ufeda'
        f15c[14][2] = '\ufedb'
        f15c[14][3] = '\ufedc'
        f15c[14][4] = '\ufed9'
        f15c[15][0] = '\u0645'
        f15c[15][1] = '\ufee2'
        f15c[15][2] = '\ufee3'
        f15c[15][3] = '\ufee4'
        f15c[15][4] = '\ufee1'
        f15c[16][0] = '\u0646'
        f15c[16][1] = '\ufee6'
        f15c[16][2] = '\ufee7'
        f15c[16][3] = '\ufee8'
        f15c[16][4] = '\ufee5'
        f15c[17][0] = '\u062a'
        f15c[17][1] = '\ufe96'
        f15c[17][2] = '\ufe97'
        f15c[17][3] = '\ufe98'
        f15c[17][4] = '\ufe95'
        f15c[18][0] = '\u0627'
        f15c[18][1] = '\ufe8e'
        f15c[18][2] = '\ufe8d'
        f15c[18][3] = '\ufe8e'
        f15c[18][4] = '\ufe8d'
        f15c[19][0] = '\u0644'
        f15c[19][1] = '\ufede'
        f15c[19][2] = '\ufedf'
        f15c[19][3] = '\ufee0'
        f15c[19][4] = '\ufedd'
        f15c[20][0] = '\u0628'
        f15c[20][1] = '\ufe90'
        f15c[20][2] = '\ufe91'
        f15c[20][3] = '\ufe92'
        f15c[20][4] = '\ufe8f'
        f15c[21][0] = '\u064a'
        f15c[21][1] = '\ufef2'
        f15c[21][2] = '\ufef3'
        f15c[21][3] = '\ufef4'
        f15c[21][4] = '\ufef1'
        f15c[22][0] = '\u0633'
        f15c[22][1] = '\ufeb2'
        f15c[22][2] = '\ufeb3'
        f15c[22][3] = '\ufeb4'
        f15c[22][4] = '\ufeb1'
        f15c[23][0] = '\u0634'
        f15c[23][1] = '\ufeb6'
        f15c[23][2] = '\ufeb7'
        f15c[23][3] = '\ufeb8'
        f15c[23][4] = '\ufeb5'
        f15c[24][0] = '\u0638'
        f15c[24][1] = '\ufec6'
        f15c[24][2] = '\ufec7'
        f15c[24][3] = '\ufec8'
        f15c[24][4] = '\ufec5'
        f15c[25][0] = '\u0632'
        f15c[25][1] = '\ufeb0'
        f15c[25][2] = '\ufeaf'
        f15c[25][3] = '\ufeb0'
        f15c[25][4] = '\ufeaf'
        f15c[26][0] = '\u0648'
        f15c[26][1] = '\ufeee'
        f15c[26][2] = '\ufeed'
        f15c[26][3] = '\ufeee'
        f15c[26][4] = '\ufeed'
        f15c[27][0] = '\u0629'
        f15c[27][1] = '\ufe94'
        f15c[27][2] = '\ufe93'
        f15c[27][3] = '\ufe93'
        f15c[27][4] = '\ufe93'
        f15c[28][0] = '\u0649'
        f15c[28][1] = '\ufef0'
        f15c[28][2] = '\ufeef'
        f15c[28][3] = '\ufef0'
        f15c[28][4] = '\ufeef'
        f15c[29][0] = '\u0631'
        f15c[29][1] = '\ufeae'
        f15c[29][2] = '\ufead'
        f15c[29][3] = '\ufeae'
        f15c[29][4] = '\ufead'
        f15c[30][0] = '\u0624'
        f15c[30][1] = '\ufe86'
        f15c[30][2] = '\ufe85'
        f15c[30][3] = '\ufe86'
        f15c[30][4] = '\ufe85'
        f15c[31][0] = '\u0621'
        f15c[31][1] = '\ufe80'
        f15c[31][2] = '\ufe80'
        f15c[31][3] = '\ufe80'
        f15c[31][4] = '\ufe80'
        f15c[32][0] = '\u0626'
        f15c[32][1] = '\ufe8a'
        f15c[32][2] = '\ufe8b'
        f15c[32][3] = '\ufe8c'
        f15c[32][4] = '\ufe89'
        f15c[33][0] = '\u0623'
        f15c[33][1] = '\ufe84'
        f15c[33][2] = '\ufe83'
        f15c[33][3] = '\ufe84'
        f15c[33][4] = '\ufe83'
        f15c[34][0] = '\u0622'
        f15c[34][1] = '\ufe82'
        f15c[34][2] = '\ufe81'
        f15c[34][3] = '\ufe82'
        f15c[34][4] = '\ufe81'
        f15c[35][0] = '\u0625'
        f15c[35][1] = '\ufe88'
        f15c[35][2] = '\ufe87'
        f15c[35][3] = '\ufe88'
        f15c[35][4] = '\ufe87'
        f15c[36][0] = '\ufefb'
        f15c[36][1] = '\ufefc'
        f15c[36][2] = '\ufefb'
        f15c[36][3] = '\ufefc'
        f15c[36][4] = '\ufefb'
        f15c[37][0] = '\ufef9'
        f15c[37][1] = '\ufefa'
        f15c[37][2] = '\ufef9'
        f15c[37][3] = '\ufefa'
        f15c[37][4] = '\ufef9'
        f15c[38][0] = '\ufef7'
        f15c[38][1] = '\ufef8'
        f15c[38][2] = '\ufef7'
        f15c[38][3] = '\ufef8'
        f15c[38][4] = '\ufef7'
        f15c[39][0] = '\ufef5'
        f15c[39][1] = '\ufef6'
        f15c[39][2] = '\ufef5'
        f15c[39][3] = '\ufef6'
        f15c[39][4] = '\ufef5'

        val trim = str.trim()
        val sb = StringBuilder()
        var i = 0
        while (i < trim.length) {
            val c = trim[i]
            if (c != '\u0644') {
                sb.append(c)
            } else if (i == trim.length - 1) {
                sb.append(c)
            } else {
                when (trim[i + 1]) {
                    '\u0627' -> { sb.append('\ufefb'); i++ }
                    '\u0625' -> { sb.append('\ufef9'); i++ }
                    '\u0623' -> { sb.append('\ufef7'); i++ }
                    '\u0622' -> { sb.append('\ufef5'); i++ }
                    else -> sb.append(c)
                }
            }
            i++
        }
        val str2 = sb.toString()
        val cArr = CharArray(str2.length)
        i = 0
        while (i < str2.length) {
            var found = false
            var i3 = -1
            for (i4 in 0 until f13a) {
                for (i5 in 0 until f14b) {
                    if (f15c[i4][i5] == str2[i]) {
                        found = true
                        i3 = i4
                        break
                    }
                }
                if (found) break
            }
            if (found) {
                val hasNext = if (i == str2.length - 1) false
                else (m28d(str2[i + 1]) || m29e(str2[i + 1]))
                val hasPrev = if (i == 0) false else m28d(str2[i - 1])
                cArr[i] = when {
                    hasPrev && hasNext -> f15c[i3][3]
                    hasPrev && !hasNext -> f15c[i3][1]
                    !hasPrev && hasNext -> f15c[i3][2]
                    else -> f15c[i3][4]
                }
            } else {
                cArr[i] = str2[i]
            }
            i++
        }
        return String(m27b(cArr, z))
    }

    private fun m30a(c: Char): Boolean {
        val cArr = charArrayOf('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '~', '!', '@', '#', '$', '%', '^', '&', '*', '(', ')', '-', '_', '+', '=', '{', '}', '[', ']', '\\', '|', ':', ';', '<', '>', ',', '.', '/', '?', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669', '\u0660')
        if (cArr.any { it == c }) return true
        val bArr = byteArrayOf(97, 98, 99, 100, 101, 102, 103, 104, 105, 96)
        return bArr.any { it == c.code.toByte() }
    }

    private fun m31a(cArr: CharArray, z: Boolean): CharArray {
        for (i in cArr.indices) {
            if (m32c(cArr[i])) {
                cArr[i] = when {
                    cArr[i] == '0' || cArr[i] == '`' -> if (z) '`' else '0'
                    cArr[i] == '1' || cArr[i] == 'a' -> if (z) 'a' else '1'
                    cArr[i] == '2' || cArr[i] == 'b' -> if (z) 'b' else '2'
                    cArr[i] == '3' || cArr[i] == 'c' -> if (z) 'c' else '3'
                    cArr[i] == '4' || cArr[i] == 'd' -> if (z) 'd' else '4'
                    cArr[i] == '5' || cArr[i] == 'e' -> if (z) 'e' else '5'
                    cArr[i] == '6' || cArr[i] == 'f' -> if (z) 'f' else '6'
                    cArr[i] == '7' || cArr[i] == 'g' -> if (z) 'g' else '7'
                    cArr[i] == '8' || cArr[i] == 'h' -> if (z) 'h' else '8'
                    cArr[i] == '9' || cArr[i] == 'i' -> if (z) 'i' else '9'
                    else -> cArr[i]
                }
            }
        }
        return cArr
    }

    private fun m32c(c: Char): Boolean {
        val bArr = byteArrayOf(49, 50, 51, 52, 53, 54, 55, 56, 57, 48, 97, 98, 99, 100, 101, 102, 103, 104, 105, 96)
        return bArr.any { it == c.code.toByte() }
    }
}
