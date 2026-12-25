package com.example.domain.cards

/**
 * Explicit specification for extending a sequential batch past usernames
 * that already exist on the router (unused cards), so the requested
 * count is delivered in full without ever recreating an existing card.
 *
 * The UI generation paths already skip occupied names against a fresh
 * sync; this spec closes the narrow race where another operator/device
 * creates a colliding name between that sync and the repository's own
 * prefetch. It is passed explicitly — never inferred from usernames —
 * because prefix/suffix boundaries and the password scheme cannot be
 * guessed safely. `null` (import, resume, random naming, voucher
 * printer) keeps the previous behaviour exactly: an existing name is a
 * named failure, never silently replaced.
 */
data class SequentialExtensionSpec(
    val prefix: String,
    val suffix: String,
    /** First number after the last actually generated name. */
    val nextCandidate: Long,
    /** Builds the password for a replacement username under the same
     *  scheme the operator chose (empty / same-as-username / fixed /
     *  random with the operator's pool and length). */
    val passwordFor: (String) -> String,
)

sealed interface SequentialExtensionResult {
    data class Success(
        val cards: List<ParallelCard>,
        val replacedCount: Int,
    ) : SequentialExtensionResult

    data class Failure(val reasonAr: String) : SequentialExtensionResult
}

/**
 * Replaces, in place (same count, order and indices), every card whose
 * username already exists on the router with the next free sequential
 * name at or after [SequentialExtensionSpec.nextCandidate]. Replacement
 * candidates skip both existing router names and names already in the
 * batch. Any limit breach (number range, name length, attempt cap) is
 * an explicit failure before any journal or router write — never a
 * silent partial batch.
 */
fun replaceCollidingSequential(
    cards: List<ParallelCard>,
    existingNames: Set<String>,
    spec: SequentialExtensionSpec,
    maxNameLength: Int,
): SequentialExtensionResult {
    val colliding = cards.indices.filter { cards[it].username in existingNames }
    if (colliding.isEmpty()) {
        return SequentialExtensionResult.Success(cards, replacedCount = 0)
    }
    val taken = existingNames.toMutableSet()
    cards.forEach { taken.add(it.username) }
    val result = cards.toMutableList()
    var candidate = spec.nextCandidate
    var attempts = 0
    val maxAttempts = colliding.size + 100_000
    for (index in colliding) {
        var replacement: String? = null
        while (replacement == null) {
            if (++attempts > maxAttempts) {
                return SequentialExtensionResult.Failure(
                    "تعذر تمديد التسلسل لتعويض الأسماء الموجودة على الراوتر " +
                        "ضمن حد المحاولات؛ لم يُنشأ أي كرت. غيّر رقم البداية أو البادئة."
                )
            }
            if (candidate > Int.MAX_VALUE) {
                return SequentialExtensionResult.Failure(
                    "تجاوز تمديد التسلسل أكبر رقم مدعوم لتعويض الأسماء " +
                        "الموجودة على الراوتر؛ لم يُنشأ أي كرت. غيّر رقم البداية أو البادئة."
                )
            }
            val name = "${spec.prefix}${candidate++}${spec.suffix}"
            if (name in taken) continue
            if (name.length > maxNameLength) {
                return SequentialExtensionResult.Failure(
                    "تمديد التسلسل لتعويض الأسماء الموجودة يجعل اسم المستخدم " +
                        "أطول من $maxNameLength حرفاً؛ لم يُنشأ أي كرت. " +
                        "قصّر البادئة أو اللاحقة أو غيّر رقم البداية."
                )
            }
            replacement = name
        }
        taken.add(replacement)
        result[index] = ParallelCard(
            username = replacement,
            password = spec.passwordFor(replacement),
            profile = cards[index].profile,
        )
    }
    return SequentialExtensionResult.Success(result, replacedCount = colliding.size)
}
