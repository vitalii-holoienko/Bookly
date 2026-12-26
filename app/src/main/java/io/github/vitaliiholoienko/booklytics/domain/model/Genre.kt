package io.github.vitaliiholoienko.booklytics.domain.model

enum class Genre(val subject: String) {
    Fantasy("fantasy"),
    ScienceFiction("science fiction"),
    Mystery("mystery"),
    Thriller("thriller"),
    Romance("romance"),
    Horror("horror"),
    HistoricalFiction("historical fiction"),
    Classics("classic literature"),
    YoungAdult("young adult fiction"),
    Biography("biography"),
    SelfHelp("self-help"),
    Business("business"),
    Psychology("psychology"),
    Philosophy("philosophy"),
}

data class UserPreferences(
    val onboardingCompleted: Boolean,
    val favoriteGenres: Set<Genre>,
    val yearlyGoal: Int = DEFAULT_YEARLY_GOAL,
) {
    companion object {
        const val DEFAULT_YEARLY_GOAL = 24
        val GOAL_RANGE = 1..365
    }
}
