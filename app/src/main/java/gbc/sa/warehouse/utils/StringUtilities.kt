package gbc.sa.warehouse.utils

object StringUtilities {
    const val CRLF = "\r\n"
    const val LF = "\n"

    fun indexOf(inputString: String, searchPatterns: Array<String>, start: Int): Int {
        var minIndex = inputString.length
        for (pattern in searchPatterns) {
            val foundIndex = inputString.indexOf(pattern, start)
            if (foundIndex >= 0 && foundIndex < minIndex) {
                minIndex = foundIndex
            }
        }
        return if (minIndex == inputString.length) -1 else minIndex
    }

    fun split(input: String, delimiter: String): Array<String> {
        val tokens = mutableListOf<String>()
        var startOfToken = 0
        var nextDelimiter = 0
        while (nextDelimiter >= 0) {
            nextDelimiter = input.indexOf(delimiter, startOfToken)
            if (nextDelimiter >= 0) {
                tokens.add(input.substring(startOfToken, nextDelimiter))
                startOfToken = nextDelimiter + delimiter.length
            } else if (startOfToken <= input.length - 1) {
                tokens.add(input.substring(startOfToken))
            }
        }
        return tokens.toTypedArray()
    }

    fun countSubstringOccurences(stringToSearch: String, substring: String): Int {
        var position = 0
        var count = 0
        while (position >= 0) {
            position = stringToSearch.indexOf(substring, position)
            if (position >= 0) {
                count++
                position += substring.length
            }
        }
        return count
    }

    fun stripQuotes(str: String?): String? {
        if (str == null) return null
        val result = StringBuffer()
        for (i in str.indices) {
            val ch = str[i]
            if (ch != '\"') {
                result.append(ch)
            }
        }
        return result.toString()
    }

    fun padWithChar(initialString: String, padding: Char, lengthWithPadding: Int, padInFront: Boolean): String {
        val sb = StringBuffer(initialString)
        val amountToPad = lengthWithPadding - initialString.length
        for (i in 0 until amountToPad) {
            if (padInFront) {
                sb.insert(0, padding)
            } else {
                sb.append(padding)
            }
        }
        return sb.toString()
    }

    fun doesPrefixExistInArray(prefixes: Array<String>, string: String): Boolean {
        if (string.isEmpty() || prefixes.isEmpty()) return false
        for (prefix in prefixes) {
            if (prefix.isNotEmpty() && string.uppercase().startsWith(prefix.uppercase())) {
                return true
            }
        }
        return false
    }
}
