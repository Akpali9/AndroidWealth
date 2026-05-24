# GoalGetter Android - Implementation Roadmap

This document outlines the architecture and implementation details for completing the Android app conversion.

## Architecture Overview

### MVVM Pattern
```
View (Composable Screens) 
    ↓
ViewModel (State Management)
    ↓
Repository (Business Logic)
    ↓
Data Sources (Room DB + Supabase API)
```

### Data Flow
1. User interaction in Composable
2. ViewModel method called
3. Repository handles operation
4. Room DB updated immediately (offline-first)
5. Async sync to Supabase
6. State updated via Flow/StateFlow
7. UI recomposes

## Phase-by-Phase Implementation

### Phase 1: Core Screens ✅
- [x] MainActivity & Theme setup
- [x] LoginScreen (basic)
- [x] DashboardScreen (basic)
- [x] Navigation structure
- [x] Auth ViewModel
- [x] Goal ViewModel

**Next: Complete these screens with full functionality**

### Phase 2: Goal Management (Priority)
**Files to implement:**
- `ui/screens/GoalDetailScreen.kt` - View goal details, log progress
- `ui/screens/CreateGoalScreen.kt` - Create new goal form
- `ui/screens/EditGoalScreen.kt` - Edit goal properties

**Implementation notes:**
```kotlin
// GoalDetailScreen should display:
// - Goal title, description, category
// - Progress visualization (chart/graph)
// - Daily tracking inputs
// - Weekly summary
// - Edit/Delete buttons

// Create/Edit screens need:
// - Form validation
// - Category picker
// - Date pickers for start/end dates
// - Tracking type selector
```

### Phase 3: Supabase Integration
**File: `data/remote/SupabaseClient.kt`**

Implement all stub methods:

```kotlin
// Authentication
suspend fun signUp(email: String, password: String): AuthUser
suspend fun signIn(email: String, password: String): AuthUser
suspend fun signOut()
suspend fun getCurrentUser(): AuthUser?

// Goals
suspend fun upsertGoal(goal: Goal)
suspend fun getGoals(userId: String): List<Goal>
suspend fun deleteGoal(goalId: String)

// Progress
suspend fun upsertProgress(progress: GoalProgress)
suspend fun getProgress(goalId: String): List<GoalProgress>
suspend fun deleteProgress(progressId: String)

// Community
suspend fun upsertPost(post: CommunityPost)
suspend fun getCommunityFeed(): List<CommunityPost>
suspend fun deletePost(postId: String)
suspend fun likePost(postId: String)
suspend fun unlikePost(postId: String)

// User
suspend fun updateUserProfile(userId: String, user: User)
suspend fun getUser(userId: String): User?
```

**Using Ktor Client:**
```kotlin
// POST example
val response = httpClient.post<String>("$supabaseUrl/rest/v1/goals") {
    header("apikey", supabaseKey)
    header("Authorization", "Bearer $token")
    header("Content-Type", "application/json")
    body = json.encodeToString(goal)
}

// GET with filters
val response = httpClient.get<String>(
    "$supabaseUrl/rest/v1/goals?user_id=eq.$userId"
) {
    header("apikey", supabaseKey)
}
```

### Phase 4: Real-time Features
**Implement in SupabaseClient:**

```kotlin
// Real-time subscriptions for community feed
fun subscribeToCommunityFeed(
    onUpdate: (List<CommunityPost>) -> Unit
) {
    // Use Supabase Realtime with websocket
}

// Real-time goal updates
fun subscribeToGoalUpdates(
    userId: String,
    onUpdate: (List<Goal>) -> Unit
) {
    // Listen for changes on specific user's goals
}
```

### Phase 5: Offline-First Sync
**Key files:**
- `data/repository/*.kt` - Sync methods
- New: `util/SyncManager.kt` - Coordinate syncing

```kotlin
// SyncManager responsibilities:
// 1. Track sync state (syncing, idle, error)
// 2. Queue operations when offline
// 3. Retry failed syncs
// 4. Detect conflicts

class SyncManager {
    suspend fun syncAll(userId: String) {
        syncGoals(userId)
        syncProgress(userId)
        syncPosts()
    }
    
    private suspend fun syncGoals(userId: String) {
        // Get unsynced goals
        // POST each to Supabase
        // Mark as synced on success
        // Handle conflicts
    }
}
```

### Phase 6: Image Handling
**New files:**
- `util/ImageUtils.kt`
- `data/remote/ImageUploadClient.kt`

```kotlin
// Avatar upload
suspend fun uploadAvatar(userId: String, imageUri: Uri): String {
    // Upload to Supabase Storage
    // Return URL
}

// Community post images
suspend fun uploadPostImage(postId: String, imageUri: Uri): String {
    // Upload to Supabase Storage
    // Return URL
}
```

### Phase 7: Analytics & Charts
**Dependencies to add:**
```kotlin
implementation("com.github.PhilJay:MPAndroidChart:3.1.0")
// or
implementation("io.github.mxalbert1996:charts:0.2.0")
```

**Screen:**
- `ui/screens/AnalyticsScreen.kt`

**Display:**
- Progress towards goals (pie chart)
- Weekly/monthly trends (line chart)
- Category breakdown

## Testing Implementation

### Unit Tests Structure
```kotlin
// test/kotlin/com/goalgetter/app/

// ViewModel tests
viewmodel/
  ├── AuthViewModelTest.kt
  ├── GoalViewModelTest.kt
  └── CommunityViewModelTest.kt

// Repository tests
repository/
  ├── GoalRepositoryTest.kt
  ├── AuthRepositoryTest.kt
  └── CommunityRepositoryTest.kt

// DAO tests
dao/
  ├── GoalDaoTest.kt
  ├── GoalProgressDaoTest.kt
  └── UserDaoTest.kt

// Utility tests
util/
  ├── DateUtilsTest.kt
  └── CategoryUtilsTest.kt
```

### Example Test
```kotlin
@RunWith(AndroidJUnit4::class)
class GoalDaoTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private lateinit var database: AppDatabase
    private lateinit var goalDao: GoalDao
    
    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().context,
            AppDatabase::class.java
        ).build()
        goalDao = database.goalDao()
    }
    
    @Test
    suspend fun insertGoal_retrieveGoal() {
        val goal = Goal(/* ... */)
        goalDao.insert(goal)
        
        val retrieved = goalDao.getGoalById(goal.id)
        assertEquals(goal, retrieved)
    }
}
```

## UI Screens Checklist

### Login/Auth Screens
- [ ] LoginScreen - Email/password login
- [ ] SignUpScreen - Account creation
- [ ] ForgotPasswordScreen - Password reset
- [ ] SplashScreen - App startup

### Main App Screens
- [ ] DashboardScreen - Goal overview (✓ Basic)
- [ ] GoalDetailScreen - Single goal view
- [ ] CreateGoalScreen - New goal form
- [ ] EditGoalScreen - Edit existing goal
- [ ] ProgressScreen - Log daily progress
- [ ] WeeklyViewScreen - Week overview
- [ ] MonthlyViewScreen - Month overview

### Community Screens
- [ ] CommunityScreen - Feed (✓ Basic)
- [ ] CreatePostScreen - Share achievement
- [ ] UserProfilesScreen - Browse users
- [ ] UserGoalsScreen - View others' public goals

### Profile & Settings
- [ ] ProfileScreen - User profile (✓ Basic)
- [ ] SettingsScreen - App settings (✓ Basic)
- [ ] NotificationSettingsScreen - Push notifications
- [ ] PrivacyScreen - Goal privacy settings

### Additional Screens
- [ ] AnalyticsScreen - Progress charts
- [ ] CategoriesScreen - Browse by category
- [ ] SearchScreen - Find goals/users
- [ ] NotificationsScreen - Notification history

## Code Organization Best Practices

### Naming Conventions
```kotlin
// Screens
*Screen.kt - Composable screens

// ViewModels
*ViewModel.kt - State management

// DAOs
*Dao.kt - Database access objects

// Repositories
*Repository.kt - Business logic

// Models
*.kt - Data classes

// Utilities
*Utils.kt - Helper functions
```

### Import Organization
```kotlin
// 1. Android
import android.*

// 2. AndroidX
import androidx.*

// 3. Compose
import androidx.compose.*

// 4. Third-party
import io.ktor.*
import io.github.supabase.*

// 5. Internal
import com.goalgetter.app.*
```

### Styling Composables
```kotlin
@Composable
fun MyScreen(
    viewModel: MyViewModel,
    onNavigate: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    
    when {
        state.isLoading -> LoadingScreen()
        state.error != null -> ErrorScreen(state.error)
        else -> SuccessScreen(state)
    }
}
```

## Performance Considerations

### Memory
- Avoid passing large objects through Compose parameters
- Use `remember` for expensive computations
- Clean up large collections in ViewModels

### Database
- Use pagination for large lists
- Index frequently queried columns
- Use `.distinct()` on Flows to reduce emissions

### Network
- Batch operations when possible
- Implement request caching
- Use Gzip compression

### UI
- Use `LazyColumn` for long lists
- Avoid recomposing entire screens
- Profile with Compose Layout Inspector

## Dependency Management

### Current Dependencies
```
androidx.core:core-ktx:1.12.0
androidx.compose.* (Material Design 3)
androidx.lifecycle:lifecycle-*
androidx.room:room-*
io.github.supabase:*
io.ktor:ktor-client-*
org.jetbrains.kotlinx:kotlinx-*
com.google.dagger:hilt-*
```

### Adding New Dependencies
1. Update `app/build.gradle.kts`
2. Run `./gradlew build` to verify
3. Check for version conflicts
4. Update ProGuard rules if needed

## Debugging Tools

### Android Studio
- Logcat: Monitor app logs
- Layout Inspector: Inspect UI hierarchy
- Profiler: Monitor CPU, memory, network
- Database Inspector: View Room databases

### Emulator
- Network throttling: Simulate slow connections
- Battery Historian: Battery usage analysis
- Android Profiler: Real-time performance

## Submission Checklist

- [ ] All screens implemented
- [ ] Supabase integration complete
- [ ] Offline sync working
- [ ] Images uploading properly
- [ ] Real-time updates functional
- [ ] 85%+ test coverage
- [ ] ProGuard rules configured
- [ ] Version numbers updated
- [ ] Release notes written
- [ ] Screenshots captured
- [ ] App description finalized
- [ ] Privacy policy created
- [ ] Terms of service created

---

**Last Updated:** 2024
**Status:** In Development
**Next Review:** After Phase 2 completion
