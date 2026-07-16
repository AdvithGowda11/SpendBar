package com.spendbar.app

/**
 * Pulls a rupee amount out of a payment notification's text.
 *
 * This is the file you will edit most often. When a payment app changes
 * its wording and SpendBar stops catching a payment, you almost always
 * only need to add a keyword or tweak the regex HERE — nowhere else.
 */
object AmountParser {

    // Matches: ₹250   Rs.250   Rs 1,250.50   INR 1250
    private val amountRegex = Regex(
        """(?:₹|rs\.?|inr)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    // Words that mean money LEFT your account (a spend — we want these)
    private val debitWords = listOf(
        "paid", "sent", "debited", "spent", "payment of", "you paid", "debit"
    )

    // Words that mean money CAME IN (a credit — we ignore these)
    private val creditWords = listOf(
        "received", "credited", "added to", "refund", "cashback", "requested"
    )

    /** The result of a successful parse. `raw` is kept so you can debug wording. */
    data class Spend(val amount: Double, val raw: String)

    /**
     * Returns a Spend if the text looks like money going OUT, else null.
     */
    fun parse(text: String): Spend? {
        val lower = text.lowercase()

        // If it clearly looks like incoming money and nothing says it's a spend, skip it.
        if (creditWords.any { lower.contains(it) } &&
            debitWords.none { lower.contains(it) }
        ) {
            return null
        }

        val match = amountRegex.find(text) ?: return null
        val number = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
        return Spend(number, text)
    }
}
