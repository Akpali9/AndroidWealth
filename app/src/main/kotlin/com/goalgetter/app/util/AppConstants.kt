package com.goalgetter.app.util

object AppConstants {
    // Supabase Configuration
    const val SUPABASE_URL = "YOUR_SUPABASE_URL"
    const val SUPABASE_KEY = "YOUR_SUPABASE_ANON_KEY"

    // Database
    const val DATABASE_NAME = "app_database"

    // API Endpoints
    const val GOALS_TABLE = "goals"
    const val GOAL_PROGRESS_TABLE = "goal_progress"
    const val USERS_TABLE = "users"
    const val COMMUNITY_POSTS_TABLE = "community_posts"

    // Pagination
    const val DEFAULT_PAGE_SIZE = 50
    const val INITIAL_LOAD_SIZE = 20

    // Timeouts
    const val NETWORK_TIMEOUT_MS = 30000L
    const val SYNC_INTERVAL_MS = 60000L

    // Date Formats
    const val DATE_FORMAT = "yyyy-MM-dd"
    const val DISPLAY_DATE_FORMAT = "MMM d, yyyy"
    const val DISPLAY_TIME_FORMAT = "h:mm a"

    // Goal Categories
    val GOAL_CATEGORIES = listOf(
        "health",
        "career",
        "personal",
        "relationships",
        "finance"
    )

    // Tracking Types
    val TRACKING_TYPES = listOf(
        "progress",
        "habit",
        "milestone"
    )

    // Goal Statuses
    val GOAL_STATUSES = listOf(
        "active",
        "completed",
        "abandoned"
    )

    // Settings Keys (for SharedPreferences or DataStore)
    const val PREF_THEME = "theme"
    const val PREF_NOTIFICATIONS = "notifications"
    const val PREF_LAST_SYNC = "last_sync"
    const val PREF_USER_ID = "user_id"
    const val PREF_AUTH_TOKEN = "auth_token"
}
