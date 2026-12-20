package com.example.core.domain

import com.example.core.data.local.SubjectEntity
import kotlin.math.abs

/**
 * Pure grading calculation engine.
 * Formula:
 *   Final grade = Exam × 0.60 + TD × 0.40
 *   Semester average = Σ(Final grade × coefficient) / 19
 */
object GradeCalculatorEngine {

    const val EXAM_WEIGHT = 0.60
    const val TD_WEIGHT = 0.40
    const val TOTAL_COEFFICIENTS = 19.0
    const val PASS_TARGET = 10.0
    const val AMBITIOUS_TARGET = 12.0
    const val MAX_GRADE = 20.0

    fun computeFinalGrade(tdMark: Double?, examMark: Double?): Double? {
        if (tdMark == null || examMark == null) return null
        return (examMark * EXAM_WEIGHT) + (tdMark * TD_WEIGHT)
    }

    /** Exact exam mark needed on a single subject to achieve [targetFinal] given [tdMark]. */
    fun requiredExamForSubject(tdMark: Double?, targetFinal: Double): Double? {
        if (tdMark == null) return null
        return (targetFinal - tdMark * TD_WEIGHT) / EXAM_WEIGHT
    }

    /** Exact TD mark needed on a single subject to achieve [targetFinal] given [examMark]. */
    fun requiredTdForSubject(examMark: Double?, targetFinal: Double): Double? {
        if (examMark == null) return null
        return (targetFinal - examMark * EXAM_WEIGHT) / TD_WEIGHT
    }

    /** Weighted progress (0..100%) using subject understanding percentages and coefficients. */
    fun computeWeightedUnderstanding(subjects: List<SubjectEntity>): Double {
        if (subjects.isEmpty()) return 0.0
        val totalCoef = subjects.sumOf { it.coefficient }.toDouble().coerceAtLeast(1.0)
        val weightedSum = subjects.sumOf { it.understandingPercent * it.coefficient }
        return weightedSum / totalCoef
    }

    data class TargetRequirement(
        val targetAverage: Double,
        val status: Status,
        val requiredValue: Double?, // required uniform final average (or exam mark) on missing subjects
        val remainingGapPoints: Double
    ) {
        enum class Status {
            ALREADY_ACHIEVED, // Complete average >= target OR required on remaining <= 0
            ACHIEVABLE,       // 0 < required <= 20
            IMPOSSIBLE,       // required > 20 OR complete average < target
            MISSING_TD_INPUT  // cannot compute exact exam-only requirement without TD marks
        }
    }

    data class SemesterSummary(
        val totalCoefficients: Double,
        val completedCoefficients: Double,
        val remainingCoefficients: Double,
        val earnedWeightedPoints: Double,
        val completeSemesterAverage: Double?, // non-null only when ALL subjects have TD & Exam
        val partialKnownAverage: Double?,     // average among subjects with BOTH TD & Exam entered
        val passRequirementByRemainingFinal: TargetRequirement,
        val goalRequirementByRemainingFinal: TargetRequirement,
        val passUniformExamRequirement: TargetRequirement?,
        val goalUniformExamRequirement: TargetRequirement?,
        val subjectsWithMissingMarks: Int
    )

    fun calculateSemester(subjects: List<SubjectEntity>): SemesterSummary {
        val totalCoef = subjects.sumOf { it.coefficient }.toDouble().let {
            if (it > 0.0) it else TOTAL_COEFFICIENTS
        }

        var completedCoef = 0.0
        var earnedPoints = 0.0
        var missingCount = 0

        subjects.forEach { subject ->
            val finalGrade = computeFinalGrade(subject.tdMark, subject.examMark)
            if (finalGrade != null) {
                completedCoef += subject.coefficient
                earnedPoints += finalGrade * subject.coefficient
            } else {
                missingCount++
            }
        }

        val remainingCoef = (totalCoef - completedCoef).coerceAtLeast(0.0)
        val completeAverage = if (subjects.isNotEmpty() && missingCount == 0) {
            earnedPoints / totalCoef
        } else {
            null
        }
        val partialAverage = if (completedCoef > 0.0) earnedPoints / completedCoef else null

        val passByFinal = computeRemainingFinalRequirement(
            targetAverage = PASS_TARGET,
            totalCoef = totalCoef,
            earnedWeightedPoints = earnedPoints,
            remainingCoef = remainingCoef
        )
        val goalByFinal = computeRemainingFinalRequirement(
            targetAverage = AMBITIOUS_TARGET,
            totalCoef = totalCoef,
            earnedWeightedPoints = earnedPoints,
            remainingCoef = remainingCoef
        )

        // Uniform Exam mark requirement across subjects that HAVE a TD mark (or no missing TD) and are MISSING an Exam mark
        val passExamReq = computeUniformExamRequirement(subjects, PASS_TARGET, totalCoef)
        val goalExamReq = computeUniformExamRequirement(subjects, AMBITIOUS_TARGET, totalCoef)

        return SemesterSummary(
            totalCoefficients = totalCoef,
            completedCoefficients = completedCoef,
            remainingCoefficients = remainingCoef,
            earnedWeightedPoints = earnedPoints,
            completeSemesterAverage = completeAverage,
            partialKnownAverage = partialAverage,
            passRequirementByRemainingFinal = passByFinal,
            goalRequirementByRemainingFinal = goalByFinal,
            passUniformExamRequirement = passExamReq,
            goalUniformExamRequirement = goalExamReq,
            subjectsWithMissingMarks = missingCount
        )
    }

    private fun computeRemainingFinalRequirement(
        targetAverage: Double,
        totalCoef: Double,
        earnedWeightedPoints: Double,
        remainingCoef: Double
    ): TargetRequirement {
        val targetTotalPoints = targetAverage * totalCoef
        val gapPoints = targetTotalPoints - earnedWeightedPoints

        if (remainingCoef <= 0.0001) {
            return TargetRequirement(
                targetAverage = targetAverage,
                status = if (gapPoints <= 0.0001) {
                    TargetRequirement.Status.ALREADY_ACHIEVED
                } else {
                    TargetRequirement.Status.IMPOSSIBLE
                },
                requiredValue = null,
                remainingGapPoints = gapPoints
            )
        }

        val requiredAvgOnRemaining = gapPoints / remainingCoef
        val status = when {
            requiredAvgOnRemaining <= 0.0001 -> TargetRequirement.Status.ALREADY_ACHIEVED
            requiredAvgOnRemaining > MAX_GRADE -> TargetRequirement.Status.IMPOSSIBLE
            else -> TargetRequirement.Status.ACHIEVABLE
        }
        return TargetRequirement(
            targetAverage = targetAverage,
            status = status,
            requiredValue = requiredAvgOnRemaining,
            remainingGapPoints = gapPoints
        )
    }

    /**
     * Solves for a uniform exam score X across all subjects missing an exam mark,
     * provided every subject has a TD mark entered.
     */
    private fun computeUniformExamRequirement(
        subjects: List<SubjectEntity>,
        targetAverage: Double,
        totalCoef: Double
    ): TargetRequirement? {
        val missingExams = subjects.filter { it.examMark == null }
        if (missingExams.isEmpty()) return null
        if (subjects.any { it.tdMark == null }) {
            return TargetRequirement(
                targetAverage = targetAverage,
                status = TargetRequirement.Status.MISSING_TD_INPUT,
                requiredValue = null,
                remainingGapPoints = 0.0
            )
        }

        val fixedPoints = subjects.sumOf { s ->
            val tdPart = (s.tdMark ?: 0.0) * TD_WEIGHT * s.coefficient
            val examPart = (s.examMark ?: 0.0) * EXAM_WEIGHT * s.coefficient
            tdPart + examPart
        }
        val missingExamCoef = missingExams.sumOf { it.coefficient }.toDouble()
        val gapPoints = (targetAverage * totalCoef) - fixedPoints
        val requiredExam = gapPoints / (missingExamCoef * EXAM_WEIGHT)

        val status = when {
            requiredExam <= 0.0001 -> TargetRequirement.Status.ALREADY_ACHIEVED
            requiredExam > MAX_GRADE -> TargetRequirement.Status.IMPOSSIBLE
            else -> TargetRequirement.Status.ACHIEVABLE
        }
        return TargetRequirement(
            targetAverage = targetAverage,
            status = status,
            requiredValue = requiredExam,
            remainingGapPoints = gapPoints
        )
    }

    fun parseScoreOrNull(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        val value = normalized.toDoubleOrNull() ?: return null
        return value.takeIf { it in 0.0..MAX_GRADE }
    }

    fun nearlyZero(value: Double): Boolean = abs(value) < 0.005
}
