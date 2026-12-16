// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

/**
 * One Analytics event, named and shaped by the naming scheme shared with Picmorrow (docs/analytics-events.md):
 * snake_case names, object then past-tense verb, and params with short fixed values, never text the user typed.
 */
class AnalyticsEvent(val name: String, val params: Map<String, String> = emptyMap()) {
    init {
        require(name.matches(NAME_PATTERN)) { "Event name must be snake_case and at most 40 characters: $name" }
        require(params.keys.all { it.matches(NAME_PATTERN) }) { "Param names must be snake_case: ${params.keys}" }
    }

    override fun equals(other: Any?): Boolean = other is AnalyticsEvent && other.name == name && other.params == params

    override fun hashCode(): Int = 31 * name.hashCode() + params.hashCode()

    override fun toString(): String = "$name$params"

    companion object {
        private val NAME_PATTERN = Regex("[a-z][a-z0-9_]{0,39}")
        private const val SMALL_COUNT = 5
        private const val MEDIUM_COUNT = 20

        /** Counts go out as buckets, so no exact figure is sent: "0", "1-5", "6-20" or "21+". */
        fun countBucket(count: Int): String = when {
            count <= 0 -> "0"
            count <= SMALL_COUNT -> "1-5"
            count <= MEDIUM_COUNT -> "6-20"
            else -> "21+"
        }

        /** Enum names as fixed lower-case values, e.g. PHONEPE -> "phonepe". */
        fun valueOf(enum: Enum<*>?): String = enum?.name?.lowercase() ?: "none"
    }
}
