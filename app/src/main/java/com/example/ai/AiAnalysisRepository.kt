package com.example.ai

import com.example.data.AiAnalysisEntity
import com.example.data.WingoResultEntity
import kotlin.math.roundToInt

data class StatisticalSnapshot(
    val gameMode: String,
    val periodNumber: String,
    val sampleSize: Int,
    val numberCounts: List<Int>, // index 0..9
    val bigCount: Int,
    val smallCount: Int,
    val redCount: Int,
    val greenCount: Int,
    val violetCount: Int,
    val hotNumbers: List<Int>,
    val coldNumbers: List<Int>,
    val latestStreakLabel: String,
    val dominantSize: String,
    val dominantSizePct: Int,
    val dominantColor: String,
    val dominantColorPct: Int,
    val narrativeSummary: String,
    val isPlaceholderResponse: Boolean = true
)

/**
 * Single AI boundary interface so cloud Gemini (via Firebase AI Logic) can be plugged in
 * seamlessly once Firebase is enabled, while keeping zero direct API keys in client code.
 */
interface AiAnalysisRepository {
    suspend fun analyzeHistoricalData(
        gameMode: String,
        periodNumber: String,
        history: List<WingoResultEntity>
    ): StatisticalSnapshot
}

/**
 * Local placeholder implementation used because Firebase setup was declined.
 * Calculates real descriptive statistics from the on-device Room dataset and pairs them
 * with clearly labeled sample narrative text (never claims future results or guarantees).
 */
class LocalPlaceholderAiRepository : AiAnalysisRepository {
    override suspend fun analyzeHistoricalData(
        gameMode: String,
        periodNumber: String,
        history: List<WingoResultEntity>
    ): StatisticalSnapshot {
        val sample = history.take(50)
        val total = sample.size
        val counts = MutableList(10) { 0 }
        var bigCount = 0
        var smallCount = 0
        var redCount = 0
        var greenCount = 0
        var violetCount = 0

        sample.forEach { entry ->
            if (entry.number in 0..9) counts[entry.number]++
            if (entry.sizeLabel == "BIG") bigCount++ else smallCount++
            if (entry.primaryColor == "GREEN") greenCount++ else redCount++
            if (entry.hasViolet) violetCount++
        }

        val sortedByFreq = (0..9).sortedByDescending { counts[it] }
        val hotNumbers = sortedByFreq.take(3)
        val coldNumbers = sortedByFreq.takeLast(3).reversed()

        val dominantSize = if (bigCount >= smallCount) "BIG" else "SMALL"
        val dominantSizePct = if (total > 0) ((maxOf(bigCount, smallCount) * 100f) / total).roundToInt() else 50
        val dominantColor = if (greenCount >= redCount) "GREEN" else "RED"
        val dominantColorPct = if (total > 0) ((maxOf(greenCount, redCount) * 100f) / total).roundToInt() else 50

        val streakLabel = computeLatestStreak(sample)
        val modeLabel = if (gameMode == "30S") "Wingo 30s" else "Wingo 1m"
        val summary = if (total == 0) {
            "[Sample Statistical Note] No historical records found for $modeLabel yet. Add entries or enable practice round recording to inspect distributions."
        } else {
            "[Sample Statistical Note] Across the last $total $modeLabel records, $dominantSize appeared $dominantSizePct% of the time and $dominantColor led at $dominantColorPct%. Most frequent digits: ${hotNumbers.joinToString(", ")}. Least frequent: ${coldNumbers.joinToString(", ")}. Latest run: $streakLabel. Reminder: past distributions are experimental and independent — they do not confirm future outcomes."
        }

        return StatisticalSnapshot(
            gameMode = gameMode,
            periodNumber = periodNumber,
            sampleSize = total,
            numberCounts = counts,
            bigCount = bigCount,
            smallCount = smallCount,
            redCount = redCount,
            greenCount = greenCount,
            violetCount = violetCount,
            hotNumbers = hotNumbers,
            coldNumbers = coldNumbers,
            latestStreakLabel = streakLabel,
            dominantSize = dominantSize,
            dominantSizePct = dominantSizePct,
            dominantColor = dominantColor,
            dominantColorPct = dominantColorPct,
            narrativeSummary = summary,
            isPlaceholderResponse = true
        )
    }

    private fun computeLatestStreak(sample: List<WingoResultEntity>): String {
        if (sample.isEmpty()) return "None"
        val firstSize = sample.first().sizeLabel
        var count = 0
        for (item in sample) {
            if (item.sizeLabel == firstSize) count++ else break
        }
        return "$count× $firstSize"
    }
}

fun StatisticalSnapshot.toEntity(): AiAnalysisEntity = AiAnalysisEntity(
    gameMode = gameMode,
    periodNumber = periodNumber,
    sampleSize = sampleSize,
    dominantSize = dominantSize,
    dominantSizePct = dominantSizePct,
    dominantColor = dominantColor,
    dominantColorPct = dominantColorPct,
    hotNumbersCsv = hotNumbers.joinToString(","),
    coldNumbersCsv = coldNumbers.joinToString(","),
    summaryText = narrativeSummary,
    isPlaceholder = isPlaceholderResponse
)
