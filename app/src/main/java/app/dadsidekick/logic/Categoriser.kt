package app.dadsidekick.logic

import app.dadsidekick.data.Category
import app.dadsidekick.data.INFO_PLACEHOLDER
import app.dadsidekick.data.InfoEntry

/** Simple keyword rules. The person adding can always change the category before sending. */
object Categoriser {
    private val babyWords = Regex(
        """\b(napp(y|ies)|wipes?|feed(s|ing)?|bottles?|formula|milk|naps?|sleep|bedtime|bath|muslins?|pram|cot|buggy|""" +
            """health visitor|\d+\s*week check|jabs?|vaccin\w*|baby|steriliser)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val othersWords = Regex(
        """\b(mum|mom|dad|mother|father|nan|nana|gran|granny|grandma|grandad|grandpa|auntie|aunt|uncle|""" +
            """friends?|sister|brother|birthday|card|flowers|neighbou?r|work|boss)\b""",
        RegexOption.IGNORE_CASE,
    )
    // The doer talking about the planner, or the planner talking about herself.
    private val partnerWordsForDoer = Regex("""\b(her|she|wife|husband|partner|him|his)\b""", RegexOption.IGNORE_CASE)
    private val selfWordsForPlanner = Regex("""\b(my|me|i)\b""", RegexOption.IGNORE_CASE)

    /**
     * Categories are always from the doer's side: BABY, PARTNER (the planner), ME (the doer), OTHERS.
     * [partnerName] is the planner's name when the doer adds, and the doer's name when the planner adds.
     */
    fun guess(text: String, babyName: String, partnerName: String, fromPlanner: Boolean): Category {
        fun mentions(name: String) =
            name.isNotBlank() && Regex("""\b${Regex.escape(name)}('s)?\b""", RegexOption.IGNORE_CASE).containsMatchIn(text)
        return when {
            mentions(babyName) || babyWords.containsMatchIn(text) -> Category.BABY
            othersWords.containsMatchIn(text) -> Category.OTHERS
            fromPlanner && selfWordsForPlanner.containsMatchIn(text) -> Category.PARTNER
            fromPlanner && mentions(partnerName) -> Category.ME
            fromPlanner -> Category.OTHERS
            mentions(partnerName) || partnerWordsForDoer.containsMatchIn(text) -> Category.PARTNER
            else -> Category.ME
        }
    }

    /** The Need-to-know detail whose label appears in the text ("nappies" matches "Nappies"). */
    fun matchInfo(text: String, entries: List<InfoEntry>): String? = entries.firstOrNull { entry ->
        val label = entry.label.trim()
        if (label.isEmpty() || entry.value.isBlank() || entry.value == INFO_PLACEHOLDER) return@firstOrNull false
        val stem = label.lowercase().removeSuffix("s").removeSuffix("ie")
        text.lowercase().contains(stem)
    }?.value
}
