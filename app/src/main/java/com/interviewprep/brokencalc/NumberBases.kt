package com.interviewprep.brokencalc

import android.annotation.SuppressLint
import android.content.Context

interface NumberBase {
    val title: String
    fun convert(number: Long): String
}

object Hex : NumberBase {
    override val title = "HEX"
    override fun convert(number: Long) = number.toString(16).uppercase()
}

object Binary : NumberBase {
    override val title = "BIN"
    override fun convert(number: Long) = number.toString(2)
}

object Octal : NumberBase {
    override val title = "OCT"
    override fun convert(number: Long) = number.toString(8)
}

val allBases = listOf(Hex, Binary, Octal)

// remember the base for next time
fun saveBase(base: NumberBase) {
    MainActivity.prefs.edit().putString("number_base", base.javaClass.simpleName).apply()
}

fun loadBase(): NumberBase {
    val saved = MainActivity.prefs.getString("number_base", "Hex")
    if (saved == "Binary") return Binary
    if (saved == "Octal") return Octal
    return Hex
}

// a new base only needs a text file in res/raw, no code changes
@SuppressLint("DiscouragedApi")
fun baseNote(context: Context, base: NumberBase): String {
    val id = context.resources.getIdentifier(base.title.lowercase() + "_note", "raw", context.packageName)
    if (id == 0) return "" // not every base has a note
    return context.resources.openRawResource(id).bufferedReader().readText().trim()
}

// the fun ones. they're only created when somebody asks for them, so the dialog opens fast
interface ExtraFormat {
    fun format(number: Long): String
}

class RomanFormat : ExtraFormat {
    override fun format(number: Long): String {
        if (number < 1 || number > 3999) return "Roman: only 1 to 3999"
        val values = listOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
        val letters = listOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
        var rest = number
        var result = ""
        for (i in 0 until values.size) {
            while (rest >= values[i]) {
                result += letters[i]
                rest -= values[i]
            }
        }
        return "Roman: " + result
    }
}

class Base36Format : ExtraFormat {
    override fun format(number: Long) = "Base 36: " + number.toString(36).uppercase()
}

val extraFormats = listOf(RomanFormat::class.java, Base36Format::class.java)

fun extraLines(number: Long): List<String> {
    val lines = ArrayList<String>()
    for (type in extraFormats) {
        val format = type.getDeclaredConstructor().newInstance() as ExtraFormat
        lines.add(format.format(number))
    }
    return lines
}
