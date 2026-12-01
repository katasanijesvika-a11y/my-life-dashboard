package com.example.data

import com.example.data.local.DateUtils
import com.example.data.local.StudySessionEntity
import com.example.data.local.StudyTaskEntity
import kotlin.math.roundToInt

data class SubjectStudySummary(
    val subject: String,
    val totalMinutes: Int,
    val todayMinutes: Int,
    val sessionCount: Int,
    val shareRatio: Float,
    val formattedDuration: String
) {
    val sharePercent: Int
        get() = (shareRatio * 100f).roundToInt().coerceIn(0, 100)
}

object StudyPlannerCalculator {
    val DURATION_PRESETS_MINS = listOf(15, 25, 45, 60, 90, 120)
    val DEFAULT_SUBJECTS = listOf("DBMS", "Algorithms", "Design", "Languages", "Mathematics", "Physics")

    fun normalizeSubject(raw: String): String {
        val cleaned = raw.trim().replace(Regex("\\s+"), " ")
        return if (cleaned.isBlank()) "General" else cleaned
    }

    fun formatDuration(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val hours = safe / 60
        val remMins = safe % 60
        return when {
            hours == 0 -> "${remMins}m"
            remMins == 0 -> "${hours}h"
            else -> "${hours}h ${remMins}m"
        }
    }

    fun totalStudyMinutes(sessions: List<StudySessionEntity>): Int {
        return sessions.sumOf { it.durationMinutes.coerceAtLeast(0) }
    }

    fun todayStudyMinutes(
        sessions: List<StudySessionEntity>,
        todayKey: String = DateUtils.todayKey()
    ): Int {
        return sessions
            .filter { it.date == todayKey }
            .sumOf { it.durationMinutes.coerceAtLeast(0) }
    }

    fun collectAvailableSubjects(
        sessions: List<StudySessionEntity>,
        tasks: List<StudyTaskEntity>,
        extraSubjects: List<String> = emptyList()
    ): List<String> {
        val seenKeys = mutableSetOf<String>()
        val result = mutableListOf<String>()
        val candidates = DEFAULT_SUBJECTS +
            tasks.map { it.subject } +
            sessions.map { it.subject } +
            extraSubjects

        candidates.forEach { candidate ->
            val normalized = normalizeSubject(candidate)
            val key = normalized.lowercase()
            if (seenKeys.add(key)) {
                result.add(normalized)
            }
        }
        return result
    }

    fun summarizeBySubject(
        sessions: List<StudySessionEntity>,
        todayKey: String = DateUtils.todayKey()
    ): List<SubjectStudySummary> {
        if (sessions.isEmpty()) return emptyList()

        data class MutableAggregate(
            val displayName: String,
            var totalMins: Int = 0,
            var todayMins: Int = 0,
            var count: Int = 0
        )

        val buckets = linkedMapOf<String, MutableAggregate>()
        sessions.forEach { session ->
            val mins = session.durationMinutes.coerceAtLeast(0)
            if (mins <= 0) return@forEach
            val display = normalizeSubject(session.subject)
            val key = display.lowercase()
            val agg = buckets.getOrPut(key) { MutableAggregate(displayName = display) }
            agg.totalMins += mins
            if (session.date == todayKey) {
                agg.todayMins += mins
            }
            agg.count += 1
        }

        val grandTotal = buckets.values.sumOf { it.totalMins }.coerceAtLeast(1)
        return buckets.values
            .map { agg ->
                SubjectStudySummary(
                    subject = agg.displayName,
                    totalMinutes = agg.totalMins,
                    todayMinutes = agg.todayMins,
                    sessionCount = agg.count,
                    shareRatio = (agg.totalMins.toFloat() / grandTotal.toFloat()).coerceIn(0f, 1f),
                    formattedDuration = formatDuration(agg.totalMins)
                )
            }
            .sortedWith(
                compareByDescending<SubjectStudySummary> { it.totalMinutes }
                    .thenByDescending { it.sessionCount }
                    .thenBy { it.subject.lowercase() }
            )
    }
}
