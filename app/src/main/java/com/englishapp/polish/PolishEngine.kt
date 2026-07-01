package com.englishapp.polish

/**
 * Offline, deterministic "polish" engine.
 *
 * This is the pure-rules tier described in design doc `04-语法与polish引擎.md`.
 * It uses NO network and NO AI model. It applies lookup tables and simple
 * transformations to make a learner's English cleaner and more correct.
 *
 * Later tiers (offline grammar engine, on-device small model) plug in on top of
 * this without changing its interface.
 */
object PolishEngine {

    data class Change(val type: String, val detail: String)

    data class Result(
        val original: String,
        val polished: String,
        val changes: List<Change>
    )

    /** Wordy phrase -> tighter replacement (case-insensitive, whole word/phrase). */
    private val wordyPhrases: List<Pair<String, String>> = listOf(
        "in order to" to "to",
        "in the event of" to "if",
        "in the event that" to "if",
        "a small number of" to "a few",
        "a large number of" to "many",
        "due to the fact that" to "because",
        "at this point in time" to "now",
        "in spite of the fact that" to "although",
        "for the purpose of" to "to",
        "in the near future" to "soon",
        "utilize" to "use",
        "leverage" to "use",
        "commence" to "start",
        "facilitate" to "help",
        "in my opinion" to "in my opinion" // kept; placeholder for future tuning
    )

    /** Filler words removed when they add no meaning. */
    private val fillerWords: List<String> = listOf(
        "basically", "actually", "really", "simply", "just", "very very"
    )

    /** Words that should always be capitalized (languages, days, months, etc.). */
    private val alwaysCapitalized: List<String> = listOf(
        "english", "chinese", "mandarin", "spanish", "french", "german",
        "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
        "january", "february", "march", "april", "may", "june", "july",
        "august", "september", "october", "november", "december"
    )

    fun polish(input: String): Result {
        val changes = mutableListOf<Change>()
        var text = input.trim()
        if (text.isEmpty()) return Result(input, input, emptyList())

        // 1) Wordy phrase tightening.
        for ((wordy, tight) in wordyPhrases) {
            if (wordy == tight) continue
            val regex = Regex("(?i)\\b${Regex.escape(wordy)}\\b")
            if (regex.containsMatchIn(text)) {
                text = regex.replace(text, tight)
                changes.add(Change("啰嗦", "\"$wordy\" → \"$tight\""))
            }
        }

        // 2) Filler word removal.
        for (filler in fillerWords) {
            val regex = Regex("(?i)\\b${Regex.escape(filler)}\\b\\s*")
            if (regex.containsMatchIn(text)) {
                text = regex.replace(text, "")
                changes.add(Change("冗词", "删除 \"$filler\""))
            }
        }

        // 3) Capitalize languages / days / months, and standalone "i".
        val tokens = text.split(" ").toMutableList()
        for (i in tokens.indices) {
            val raw = tokens[i]
            val lower = raw.lowercase().trim('.', ',', '!', '?', ';', ':')
            val trailing = raw.drop(raw.trimEnd('.', ',', '!', '?', ';', ':').length)
            if (lower == "i") {
                if (raw.trimEnd('.', ',', '!', '?', ';', ':') != "I") {
                    tokens[i] = "I$trailing"
                    changes.add(Change("大小写", "\"i\" → \"I\""))
                }
            } else if (lower in alwaysCapitalized) {
                val corrected = lower.replaceFirstChar { it.uppercase() }
                if (raw.trimEnd('.', ',', '!', '?', ';', ':') != corrected) {
                    tokens[i] = "$corrected$trailing"
                    changes.add(Change("大小写", "\"$lower\" → \"$corrected\""))
                }
            }
        }
        text = tokens.joinToString(" ")

        // 4) Collapse duplicate spaces.
        text = text.replace(Regex("\\s{2,}"), " ").trim()

        // 5) Capitalize first letter of the sentence.
        if (text.isNotEmpty() && text[0].isLowerCase()) {
            text = text.replaceFirstChar { it.uppercase() }
            changes.add(Change("大小写", "句首字母大写"))
        }

        // 6) Ensure terminal punctuation.
        if (text.isNotEmpty() && text.last() !in charArrayOf('.', '!', '?')) {
            text = "$text."
            changes.add(Change("标点", "句末补句号"))
        }

        return Result(original = input, polished = text, changes = changes)
    }
}
