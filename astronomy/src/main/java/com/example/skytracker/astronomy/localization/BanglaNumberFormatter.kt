package com.example.skytracker.astronomy.localization

object BanglaNumberFormatter {

    private val BANGLA_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun formatNumber(number: Int, isBangla: Boolean): String {
        return formatString(number.toString(), isBangla)
    }

    fun formatNumber(number: Double, isBangla: Boolean): String {
        return formatString(number.toString(), isBangla)
    }

    fun formatString(input: String, isBangla: Boolean): String {
        if (!isBangla) return input
        val sb = StringBuilder()
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(BANGLA_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
