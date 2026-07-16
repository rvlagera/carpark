package dev.themobileapps.cp3.core.dto

enum class RateIssueType(val label: String) {
    MissingTime("MISSING TIME"),
    Overlap("OVERLAP"),
    NoCoverage("NO COVERAGE")
}

class RateIssue(
    val type: RateIssueType,
    val message: String
)

class RateCoverageStatus(
    val rateType: String,
    val configured: Boolean,
    val issues: List<RateIssue>
)

class ParkerTypeRateStatus(
    val parkerType: String,
    val statuses: List<RateCoverageStatus>
) {
    val issueCount: Int
        get() = statuses.sumOf { it.issues.size }
}
