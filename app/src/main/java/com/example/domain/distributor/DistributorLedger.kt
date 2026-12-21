package com.example.domain.distributor

import com.example.data.local.LedgerEntryEntity

/**
 * Pure balance rules for the local distributor ledger.
 *
 * Owed-by-distributor = OPENING + CUSTODY − COLLECTION − EXPENSE − INCENTIVE
 *  - OPENING: debt carried in when the distributor was created.
 *  - CUSTODY: value of cards handed to the distributor (increases debt).
 *  - COLLECTION: cash received from the distributor.
 *  - EXPENSE: approved expense the distributor paid on the owner's behalf.
 *  - INCENTIVE: bonus earned, credited against what they owe.
 * A negative result means the owner owes the distributor (credit balance);
 * it is shown as such, never clamped to zero.
 */
object DistributorLedger {

    enum class EntryType(val labelAr: String, val sign: Int) {
        OPENING("رصيد افتتاحي", +1),
        CUSTODY("عهدة كروت", +1),
        COLLECTION("تحصيل نقدي", -1),
        EXPENSE("مصروف معتمد", -1),
        INCENTIVE("حافز مستحق", -1),
    }

    data class Summary(
        val opening: Int,
        val custodyAmount: Int,
        val custodyCards: Int,
        val collected: Int,
        val expenses: Int,
        val incentives: Int,
        val owed: Int,
    )

    fun summarize(entries: List<LedgerEntryEntity>): Summary {
        fun sum(type: EntryType) =
            entries.filter { it.type == type.name }.sumOf { it.amount }
        val opening = sum(EntryType.OPENING)
        val custody = sum(EntryType.CUSTODY)
        val collected = sum(EntryType.COLLECTION)
        val expenses = sum(EntryType.EXPENSE)
        val incentives = sum(EntryType.INCENTIVE)
        return Summary(
            opening = opening,
            custodyAmount = custody,
            custodyCards = entries
                .filter { it.type == EntryType.CUSTODY.name }.sumOf { it.cardCount },
            collected = collected,
            expenses = expenses,
            incentives = incentives,
            owed = opening + custody - collected - expenses - incentives,
        )
    }

    /** Validation shared by UI and any future import; null means valid. */
    fun validateEntry(type: EntryType, amount: Int, cardCount: Int): String? = when {
        amount < 0 -> "المبلغ لا يكون سالباً؛ الاتجاه من نوع القيد"
        amount == 0 && type != EntryType.OPENING -> "أدخل مبلغاً أكبر من صفر"
        cardCount < 0 -> "عدد الكروت لا يكون سالباً"
        cardCount > 0 && type != EntryType.CUSTODY ->
            "عدد الكروت يُسجَّل مع عهدة الكروت فقط"
        else -> null
    }

    fun typeOf(name: String): EntryType? =
        EntryType.entries.firstOrNull { it.name == name }
}
