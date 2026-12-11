// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/** An amount found in a spoken sentence. [fromWords] is true when it was spelled out ("two fifty"). */
internal data class SpokenAmountMatch(
    val value: Double,
    val fromWords: Boolean,
    val candidateCount: Int,
)

/**
 * Finds the amount in a list of spoken words. Speech recognizers usually write amounts as digits, but people
 * also say "1.5k", "dhai sau", "দুশো", "ಐನೂರು" or "三百", so common number words are read too.
 */
internal object SpokenAmount {
    private sealed interface Part {
        data class Value(
            val amount: Double,
            val isDigits: Boolean,
        ) : Part

        data object Hundred : Part

        data class Scale(
            val multiplier: Double,
        ) : Part
    }

    private data class Candidate(
        val value: Double,
        val startIndex: Int,
        val endIndex: Int,
        val fromWords: Boolean,
    )

    fun find(tokens: List<String>): SpokenAmountMatch? {
        val candidates = candidates(tokens).filterNot { candidate -> isDateOrTime(tokens, candidate) }
        if (candidates.isEmpty()) return null
        val nearCurrency = candidates.firstOrNull { candidate -> isNextToCurrency(tokens, candidate) }
        val chosen = nearCurrency ?: candidates.first()
        return SpokenAmountMatch(
            value = chosen.value,
            fromWords = chosen.fromWords,
            candidateCount = candidates.size,
        )
    }

    private fun candidates(tokens: List<String>): List<Candidate> {
        val found = mutableListOf<Candidate>()
        var index = 0
        while (index < tokens.size) {
            val phraseEnd = phraseEnd(tokens, index)
            if (phraseEnd > index) {
                val parts =
                    tokens
                        .subList(index, phraseEnd)
                        .mapIndexed { offset, token ->
                            partOf(token, isFirst = offset == 0)
                        }.filterNotNull()
                val value = evaluate(parts)
                if (value > 0.0) {
                    found +=
                        Candidate(
                            value = value,
                            startIndex = index,
                            endIndex = phraseEnd - 1,
                            fromWords = parts.none { it is Part.Value && it.isDigits },
                        )
                }
                index = phraseEnd
            } else {
                index++
            }
        }
        return found
    }

    /** Returns the index just after the number phrase that starts at [start], or [start] if none starts there. */
    private fun phraseEnd(
        tokens: List<String>,
        start: Int,
    ): Int {
        var end = start
        var previous: Part? = null
        var part = tokens.getOrNull(end)?.let { partOf(it, isFirst = true) }
        while (part != null && !startsNewNumber(previous, part)) {
            previous = part
            end++
            part = tokens.getOrNull(end)?.let { partOf(it, isFirst = false) }
        }
        return end
    }

    /** Two numbers said one after the other, where either was in digits, are two separate amounts. */
    private fun startsNewNumber(
        previous: Part?,
        part: Part,
    ): Boolean = previous is Part.Value && part is Part.Value && (part.isDigits || previous.isDigits)

    private fun partOf(
        token: String,
        isFirst: Boolean,
    ): Part? {
        val digits = token.toDoubleOrNull() ?: token.trimEnd('.').toDoubleOrNull()
        val word = NumberWords.values[token]
        val scale = NumberWords.scales[token]
        val cjk = NumberWords.cjkValue(token)
        return when {
            digits != null -> Part.Value(digits, isDigits = true)
            word != null -> Part.Value(word, isDigits = false)
            token in NumberWords.hundreds -> Part.Hundred
            token == "k" && isFirst -> null
            scale != null -> Part.Scale(scale)
            cjk != null -> Part.Value(cjk, isDigits = false)
            else -> null
        }
    }

    private fun evaluate(parts: List<Part>): Double {
        var total = 0.0
        var current = 0.0
        var previous: Part? = null
        parts.forEach { part ->
            when (part) {
                is Part.Value -> current = combine(current, part.amount, previous)
                Part.Hundred -> current = if (current == 0.0) HUNDRED else current * HUNDRED
                is Part.Scale -> {
                    total += (if (current == 0.0) 1.0 else current) * part.multiplier
                    current = 0.0
                }
            }
            previous = part
        }
        return total + current
    }

    /** "two fifty" means 250, while "twenty five" means 25 and "five hundred fifty" means 550. */
    private fun combine(
        current: Double,
        next: Double,
        previous: Part?,
    ): Double {
        val saidLikeHundreds = previous is Part.Value && current in SINGLE_DIGITS && next in TWO_DIGITS
        return if (saidLikeHundreds) current * HUNDRED + next else current + next
    }

    private fun isNextToCurrency(
        tokens: List<String>,
        candidate: Candidate,
    ): Boolean {
        val before = tokens.getOrNull(candidate.startIndex - 1)
        val after = tokens.getOrNull(candidate.endIndex + 1)
        return listOfNotNull(before, after).any(NumberWords::isCurrencyWord)
    }

    private fun isDateOrTime(
        tokens: List<String>,
        candidate: Candidate,
    ): Boolean {
        val after = tokens.getOrNull(candidate.endIndex + 1) ?: return false
        return after in NumberWords.dateOrTimeSuffixes
    }

    private const val HUNDRED = 100.0

    @Suppress("MagicNumber")
    private val SINGLE_DIGITS = 1.0..9.0

    @Suppress("MagicNumber")
    private val TWO_DIGITS = 10.0..99.0
}
