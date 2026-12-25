package com.example.moderation

data class ModerationResult(
    val isBlocked: Boolean,
    val matchedWord: String? = null
)

object ProfanityFilter {
    val defaultBlockedWords: List<String> = listOf(
        // Darija / Arabizi insults & slurs
        "hmar", "kalb", "mklkh", "tfo", "zamel", "qahba", "wld lqahba", "khra", "nik",
        // Arabic script variants
        "حمار", "كلب", "تفو", "زامل", "قحبة", "خرا", "مكلخ",
        // English common profanity / slurs
        "fuck", "shit", "bitch", "asshole", "bastard", "slut"
    )

    private val arabicDiacritics = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val nonWordKeepSpaces = Regex("[^\\p{L}\\p{N}\\s]+")

    /**
     * Normalizes Darija / Arabizi leetspeak (3, 7, 9, 5, 2, 8, etc.), Arabic character variants,
     * obfuscated punctuation, and repeated letters so evasion attempts are caught cleanly.
     */
    fun normalize(raw: String): String {
        var text = raw.lowercase()
            .replace(arabicDiacritics, "")
            // Arabic character canonicalization
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')

        // Arabizi / leetspeak normalization
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                '3' -> sb.append('a')
                '7' -> sb.append('h')
                '9' -> sb.append('q')
                '5' -> sb.append("kh")
                '2' -> sb.append('a')
                '8' -> sb.append("gh")
                '0' -> sb.append('o')
                '1' -> sb.append('i')
                '4' -> sb.append('a')
                '6' -> sb.append('t')
                '@' -> sb.append('a')
                '$' -> sb.append('s')
                '!' -> sb.append('i')
                else -> sb.append(ch)
            }
        }
        text = sb.toString()

        // Strip punctuation to spaces and normalize whitespace
        text = nonWordKeepSpaces.replace(text, " ").replace(Regex("\\s+"), " ").trim()

        // Collapse excessive repeated chars (e.g. "hhhmaaaar" -> "hmar")
        return collapseRepeats(text)
    }

    /**
     * Secondary normalized pass mapping Arabizi '3' -> 'e' and '9' -> 'k' for alternate spellings
     * (e.g. "9ahba" -> "kahba" / "qahba", "m3a9d" -> "meaqd").
     */
    private fun normalizeAlt(raw: String): String {
        val alt = raw.lowercase()
            .replace('3', 'e')
            .replace('9', 'k')
            .replace('7', 'h')
            .replace('2', 'a')
            .replace('0', 'o')
            .replace('1', 'i')
        return collapseRepeats(nonWordKeepSpaces.replace(alt, " ").replace(Regex("\\s+"), " ").trim())
    }

    private fun collapseRepeats(input: String): String {
        if (input.isEmpty()) return input
        val out = StringBuilder(input.length)
        var prev = '\u0000'
        for (c in input) {
            if (c != prev) {
                out.append(c)
                prev = c
            }
        }
        return out.toString()
    }

    fun check(message: String, blockedWords: List<String>): ModerationResult {
        if (message.isBlank() || blockedWords.isEmpty()) {
            return ModerationResult(false)
        }
        val primary = normalize(message)
        val alt = normalizeAlt(message)
        val primaryTokens = primary.split(' ').filter { it.isNotBlank() }.toSet()
        val altTokens = alt.split(' ').filter { it.isNotBlank() }.toSet()
        val primaryCompact = primary.replace(" ", "")
        val altCompact = alt.replace(" ", "")

        for (rawWord in blockedWords) {
            val clean = rawWord.trim()
            if (clean.isEmpty()) continue
            val normWord = normalize(clean)
            val normAlt = normalizeAlt(clean)

            val hit = if (normWord.contains(' ')) {
                // Multi-word phrase check
                primary.contains(normWord) || alt.contains(normAlt)
            } else {
                // Single word token match OR obfuscated compact match for >= 4 char words
                normWord in primaryTokens ||
                    normWord in altTokens ||
                    normAlt in primaryTokens ||
                    normAlt in altTokens ||
                    (normWord.length >= 4 && (primaryCompact == normWord || altCompact == normWord)) ||
                    // Catch spaced-out single word obfuscation (e.g. "h m a r" or "f.u.c.k")
                    (normWord.length >= 4 && Regex("(^| )(${spacedPattern(normWord)})( |$)").containsMatchIn(primary))
            }

            if (hit) {
                return ModerationResult(isBlocked = true, matchedWord = clean)
            }
        }
        return ModerationResult(false)
    }

    private fun spacedPattern(word: String): String {
        return word.toCharArray().joinToString("\\s+") { Regex.escape(it.toString()) }
    }

    fun parseWordList(csv: String): List<String> {
        return csv.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    fun serializeWordList(words: List<String>): String {
        return words.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .joinToString(",")
    }
}
