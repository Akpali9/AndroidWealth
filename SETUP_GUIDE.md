# GoalGetter Android - Setup & Implementation Guide

## Quick Start

### 1. Prerequisites
- Android Studio Flamingo or later
- Android SDK 26+ 
- JDK 17+
- Git

### 2. Clone & Open
```bash
git clone <your-repo-url>
cd GoalGetter-Android
```
Open in Android Studio: File > Open > Select project root

### 3. Configure Supabase

1. Create a Supabase project at https://supabase.com
2. Copy your credentials from Settings > API Keys:
   - Project URL (SUPABASE_URL)
   - Anon Key (SUPABASE_KEY)

3. Update `app/src/main/kotlin/com/goalgetter/app/util/AppConstants.kt`:
```kotlin
const val SUPABASE_URL = "https://your-project.supabase.co"
const val SUPABASE_KEY = "your-anon-key"
```

### 4. Set Up Supabase Database

Run these SQL queries in Supabase SQL Editor to create tables:

```sql
-- Create users table
CREATE TABLE users (
  id UUID PRIMARY KEY,
  email VARCHAR UNIQUE NOT NULL,
  display_name VARCHAR,
  avatar_url VARCHAR,
  bio TEXT,
  theme VARCHAR DEFAULT 'system',
  notifications_enabled BOOLEAN DEFAULT true,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);

-- Create goals table
CREATE TABLE goals (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES users(id),
  title VARCHAR NOT NULL,
  description TEXT,
  category VARCHAR NOT NULL,
  tracking_type VARCHAR NOT NULL,
  target_value DECIMAL,
  current_value DECIMAL,
  unit VARCHAR,
  start_date BIGINT NOT NULL,
  end_date BIGINT,
  status VARCHAR NOT NULL DEFAULT 'active',
  is_public BOOLEAN DEFAULT false,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);

-- Create goal_progress table
CREATE TABLE goal_progress (
  id UUID PRIMARY KEY,
  goal_id UUID NOT NULL REFERENCES goals(id) ON DELETE CASCADE,
  date BIGINT NOT NULL,
  value DECIMAL,
  notes TEXT,
  completed BOOLEAN DEFAULT false,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);

-- Create community_posts table
CREATE TABLE community_posts (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES users(id),
  goal_id UUID,
  content TEXT NOT NULL,
  image_url VARCHAR,
  like_count INT DEFAULT 0,
  comment_count INT DEFAULT 0,
  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL
);

-- Enable RLS (optional but recommended)
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE goals ENABLE ROW LEVEL SECURITY;
ALTER TABLE goal_progress ENABLE ROW LEVEL SECURITY;
ALTER TABLE community_posts ENABLE ROW LEVEL SECURITY;
```

### 5. Build & Run
```bash
# Build
./gradlew build

# Run on emulator or device
./gradlew installDebug

# Or use Android Studio: Run > Run 'app'
```

## Implementation Status

### ✅ Completed
- [x] Project structure & build configuration
- [x] Data layer (models, Room database, DAOs)
- [x] Repository pattern
- [x] Supabase client integration
- [x] ViewModels (Auth, Goal, GoalDetail, Community)
- [x] Theme & typography
- [x] Navigation structure
- [x] Basic screens (Login, Dashboard, Community, Profile, Settings)
- [x] Utility functions (DateUtils, CategoryUtils)

### 🚧 In Progress / TODO

**UI Screens:**
- [ ] Complete GoalDetailScreen (log progress, view analytics)
- [ ] Complete CreateGoalScreen (form validation)
- [ ] Complete CreatePostScreen (image upload)
- [ ] Improve DashboardScreen (category filters, sorting)

**Features:**
- [ ] Image upload for avatars and community posts
- [ ] Real-time updates via Supabase subscriptions
- [ ] Comment system for community posts
- [ ] Push notifications
- [ ] Analytics dashboard
- [ ] Weekly/monthly summary reports
- [ ] Achievement badges system

**Data Sync:**
- [ ] Implement actual Supabase REST API calls in SupabaseClient
- [ ] Offline-first sync with conflict resolution
- [ ] Background sync service
- [ ] Batch operations optimization

**Testing:**
- [ ] Unit tests for ViewModels
- [ ] DAO integration tests
- [ ] Repository tests with mocks
- [ ] UI tests with Compose TestingAPI

## File Locations

```
app/src/main/
├── kotlin/com/goalgetter/app/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── model/           # Data models
│   │   ├── dao/             # Database access
│   │   ├── database/        # Room DB
│   │   ├── repository/      # Business logic
│   │   └── remote/          # API client
│   ├── ui/
│   │   ├── screens/         # Composable screens
│   │   ├── theme/           # Material Design
│   │   └── viewmodel/       # ViewModels
│   ├── navigation/          # Navigation graph
│   └── util/                # Utilities
└── res/                     # Android resources
```

## Development Tips

### Adding a New Screen

1. Create screen file: `ui/screens/MyScreen.kt`
2. Create ViewModel if needed: `ui/viewmodel/MyViewModel.kt`
3. Add route to `navigation/AppNavigation.kt`:
```kotlin
composable("my-screen") {
    MyScreen(...)
}
```

### Adding Database Operations

1. Create/update DAO: `data/dao/MyDao.kt`
2. Update `AppDatabase.kt` to include new DAO
3. Create repository: `data/repository/MyRepository.kt`
4. Use in ViewModel

### Working with Supabase

1. Implement methods in `SupabaseClient.kt`
2. Call from repositories
3. Handle errors gracefully
4. Mark records as synced after success

### Debugging

Enable verbose logging in Supabase client:
```kotlin
// In SupabaseClient
println("[Supabase] Request: $request")
println("[Supabase] Response: $response")
```

Use Logcat in Android Studio:
```
adb logcat com.goalgetter.app:V
```

## Common Issues & Solutions

### Build fails: "Unresolved reference"
- Run `./gradlew clean`
- Sync Gradle files
- Invalidate Android Studio cache: File > Invalidate Caches > Clear

### Database locked error
- App might have multiple instances
- Clear app data: Settings > Apps > GoalGetter > Storage > Clear
- Rebuild and reinstall

### Supabase 401 error
- Verify SUPABASE_KEY is correct
- Check API Key permissions in Supabase dashboard
- Ensure user is authenticated

### Compose preview not working
- Make sure @Preview annotation is correct
- Function must have no parameters or all have defaults
- Sync Gradle files

## Performance Optimization

### Database Queries
- Use indexes on frequently queried columns (user_id, date)
- Pagination for large lists
- Limit queries to needed columns

### Network Requests
- Cache responses with Room
- Batch sync operations
- Implement request throttling

### Memory
- Use `remember` for expensive computations
- Clear large lists from ViewModels
- Profile with Android Profiler

## Deployment Checklist

- [ ] Remove DEBUG_MODE flags
- [ ] Update version code/name in build.gradle.kts
- [ ] Test on multiple device sizes
- [ ] Verify Supabase credentials are correct
- [ ] Enable ProGuard for release builds
- [ ] Create signed APK/AAB
- [ ] Test signed build on device
- [ ] Write release notes
- [ ] Upload to Play Store

## Resources

- [Jetpack Compose Docs](https://developer.android.com/jetpack/compose)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Supabase Android Docs](https://supabase.com/docs/guides/getting-started/quickstarts/kotlin)
- [Android Architecture](https://developer.android.com/topic/architecture)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

## Need Help?

1. Check the troubleshooting section above
2. Review the main README.md
3. Search Android documentation
4. Check Supabase support docs
5. Open a GitHub issue with details

---

Happy coding! 🎯
